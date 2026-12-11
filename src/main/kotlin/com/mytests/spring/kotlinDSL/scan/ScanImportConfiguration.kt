package com.mytests.spring.kotlinDSL.scan

import com.mytests.spring.misplacedscan.MisplacedScanConfiguration
import com.mytests.spring.placedscan.PlacedScanConfiguration
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import

// Both scanned packages lie outside the package of the application, so only these imports reach them.
@Configuration
@Import(MisplacedScanConfiguration::class, PlacedScanConfiguration::class)
class ScanImportConfiguration
