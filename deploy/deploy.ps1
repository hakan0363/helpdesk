# Deploys the GHCR image of one main commit to the local test environment and checks it (HD-65).
# Steps and rollback: docs/release-and-deployment.md
param(
    [Parameter(Mandatory = $true)][ValidatePattern('^[0-9a-f]{40}$')][string]$Sha,
    [string]$Label = 'deploy',
    [string]$Project = 'helpdesk-test',
    [int]$Port = 8080
)
$repo = Split-Path $PSScriptRoot -Parent
$env:APP_SHA = $Sha
$env:APP_PORT = "$Port"
$compose = @('compose', '-p', $Project, '--project-directory', $repo, '-f', "$repo\compose.yaml", '-f', "$PSScriptRoot\compose.deploy.yaml")
$out = @("## $Label", "Time: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')", "Image: ghcr.io/hakan0363/helpdesk:$Sha")

$watch = [Diagnostics.Stopwatch]::StartNew()
docker pull "ghcr.io/hakan0363/helpdesk:$Sha"
if ($LASTEXITCODE -ne 0) { 'PULL FAILED'; return }
$out += "Image pull: $([math]::Round($watch.Elapsed.TotalSeconds)) s"

$watch.Restart()
docker @compose up -d --no-build --wait --wait-timeout 120
if ($LASTEXITCODE -ne 0) { 'DEPLOY FAILED'; docker @compose logs --tail 40 app; return }
$out += "Start until healthy: $([math]::Round($watch.Elapsed.TotalSeconds)) s"

$id = docker @compose ps -q app
$rev = docker inspect $id --format '{{index .Config.Labels \"org.opencontainers.image.revision\"}}'
$health = (Invoke-RestMethod "http://localhost:$Port/actuator/health").status
try {
    $head = @{ 'X-Actor-Id' = 'demo-manager'; 'X-Actor-Role' = 'IT_MANAGER' }
    $api = [int](Invoke-WebRequest "http://localhost:$Port/api/tickets" -Headers $head -UseBasicParsing).StatusCode
} catch { $api = [int]$_.Exception.Response.StatusCode }
$psql = 'psql -U $POSTGRES_USER -d $POSTGRES_DB -At'
$count = 'select count(*) from tickets;' | docker @compose exec -T db sh -c $psql
$schema = 'select max(version::int) from flyway_schema_history where version is not null;' | docker @compose exec -T db sh -c $psql
$out += "Running revision: $rev", "Health: $health", "GET /api/tickets as IT manager: $api", "Tickets in the database: $count", "Schema version: V$schema", ''
$out | Tee-Object -FilePath "$PSScriptRoot\evidence.txt" -Append
