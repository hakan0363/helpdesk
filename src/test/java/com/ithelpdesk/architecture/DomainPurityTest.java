package com.ithelpdesk.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Keeps the domain package free of frameworks and of the outer layers.
 *
 * <p>Business rules are unit tested without Spring, so the domain must stay plain Java.
 * Do not weaken or skip these rules to make a build pass.
 */
@AnalyzeClasses(packages = "com.ithelpdesk", importOptions = ImportOption.DoNotIncludeTests.class)
class DomainPurityTest {

	@ArchTest
	static final ArchRule domainDoesNotUseFrameworks = noClasses()
			.that().resideInAPackage("com.ithelpdesk.domain..")
			.should().dependOnClassesThat().resideInAnyPackage(
					"org.springframework..",
					"jakarta..",
					"javax.persistence..",
					"org.hibernate..",
					"lombok..",
					"com.fasterxml.jackson..")
			.because("the domain is plain Java 21 and is tested without a framework");

	@ArchTest
	static final ArchRule domainDoesNotUseOuterLayers = noClasses()
			.that().resideInAPackage("com.ithelpdesk.domain..")
			.should().dependOnClassesThat().resideInAnyPackage(
					"com.ithelpdesk.controller..",
					"com.ithelpdesk.service..",
					"com.ithelpdesk.repository..",
					"com.ithelpdesk.config..")
			.because("outer layers depend on the domain, never the other way around");

}
