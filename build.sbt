import scala.scalanative.build.*

enablePlugins(ScalaNativePlugin)

semanticdbEnabled := true
scruffFmtOnCompile := true

name := "ally"
scalaVersion := "3.10.1"

scalacOptions ++= Seq("-Wunused:all")

libraryDependencies ++= Seq(
  "org.scala-lang.modules" %% "scala-parser-combinators" % "2.5.0",
  "com.lihaoyi" %% "os-lib" % "0.11.10",
  "com.monovore" %% "decline" % "2.6.2",
  "org.scalatest" %% "scalatest" % "3.2.20" % Test,
)

// scalatest depends on an older test-interface in the Scala Native 0.5.x series,
// which is binary compatible with the one brought in by the plugin.
libraryDependencySchemes += "org.scala-native" % "test-interface_native0.5_3" % VersionScheme.EarlySemVer

// LINKFLAGS (whitespace-separated) is appended to the linking options.
// build-with-container.sh sets it to `-static` for the musl build on Alpine.
nativeConfig ~= { cfg =>
  val extraLinkOpts =
    sys.env.getOrElse("LINKFLAGS", "").split("\\s+").filter(_.nonEmpty).toSeq
  cfg
    .withMode(Mode.releaseFast)
    .withLTO(LTO.full)
    .withGC(GC.commix)
    .withLinkingOptions(cfg.linkingOptions ++ extraLinkOpts)
}
