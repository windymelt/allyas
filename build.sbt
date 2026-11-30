scalaVersion := "3.10.1"

name := "ally"

enablePlugins(ScalaNativePlugin)

// set to Debug for compilation details (Info is default)
logLevel := Level.Info

// import to add Scala Native options
import scala.scalanative.build._

// defaults set with common options shown
nativeConfig ~= { c =>
  c.withLTO(LTO.none) // thin
    .withMode(Mode.debug) // releaseFast
    .withGC(GC.immix) // commix
    .withLinkingOptions(Seq("-static"))
}

libraryDependencies += "org.scala-lang.modules" %% "scala-parser-combinators" % "2.5.0"
libraryDependencies += "com.lihaoyi" %% "os-lib" % "0.11.10"
libraryDependencies += "com.monovore" %% "decline" % "2.6.2"
libraryDependencies += "org.scalatest" %% "scalatest" % "3.2.20" % Test

// scalatest depends on an older test-interface in the Scala Native 0.5.x series,
// which is binary compatible with the one brought in by the plugin.
libraryDependencySchemes += "org.scala-native" % "test-interface_native0.5_3" % VersionScheme.EarlySemVer
