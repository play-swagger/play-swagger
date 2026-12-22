ThisBuild / publishTo := {
  val centralSnapshots = "https://central.sonatype.com/repository/maven-snapshots/"
  if (isSnapshot.value) Some("central-snapshots" at centralSnapshots)
  else localStaging.value
}
ThisBuild / publish / skip := true
ThisBuild / scalafixDependencies ++= Seq(
  "com.sandinh" %% "scala-rewrites" % "1.1.0-M1",
  "net.pixiv" %% "scalafix-pixiv-rule" % "4.5.3",
  "com.github.xuwei-k" %% "scalafix-rules" % "0.6.30",
  "com.github.jatcwang" %% "scalafix-named-params" % "0.2.6"
)

addCommandAlias(
  "publishForExample",
  ";set ThisBuild / version := \"0.0.1-EXAMPLE\"; +publishLocal"
)

lazy val scalaV = "2.12.21"

// Scala version used by sbt 2.0.x, the oldest sbt 2 series supported by the plugin
lazy val sbt2ScalaV = "3.8.4"

lazy val root = project.in(file("."))
  .aggregate(playSwagger, sbtPlaySwagger)
  .settings(
    publish / skip := true,
    sourcesInBase := false,
    scalaVersion := scalaV
  )

lazy val playSwagger = project.in(file("core"))
  .enablePlugins(GitBranchPrompt)
  .enablePlugins(CiReleasePlugin)
  .settings(
    publish / skip := false,
    Publish.coreSettings,
    Testing.settings,
    name := "play-swagger",
    libraryDependencies ++= Dependencies.playTest(scalaVersion.value) ++
      Dependencies.playRoutesCompiler(scalaVersion.value) ++
      Dependencies.playJson(scalaVersion.value) ++
      Dependencies.enumeratum ++
      Dependencies.refined ++
      Dependencies.test ++
      Dependencies.yaml ++ Seq(
        "com.github.takezoe" %% "runtime-scaladoc-reader" % "1.1.0",
        "org.scalameta" %% "scalameta" % "4.17.3",
        "net.steppschuh.markdowngenerator" % "markdowngenerator" % "1.3.1.1",
        "joda-time" % "joda-time" % "2.14.3" % Test,
        "com.google.errorprone" % "error_prone_annotations" % "2.50.0" % Test
      ) ++
      (CrossVersion.partialVersion(scalaVersion.value) match {
        case Some((3, _)) => Seq("org.scala-lang" %% "scala3-staging" % scalaVersion.value)
        case _ => Seq.empty
      }),
    libraryDependencySchemes ++= Seq(
      "org.scala-lang.modules" %% "scala-xml" % VersionScheme.Always,
      "org.scala-lang.modules" %% "scala-parser-combinators" % VersionScheme.Always
    ),
    addCompilerPlugin("com.github.takezoe" %% "runtime-scaladoc-reader" % "1.1.0"),
    scalaVersion := scalaV,
    crossScalaVersions := Seq(scalaVersion.value, "2.13.18", "3.3.8"),
    semanticdbEnabled := true,
    semanticdbVersion := scalafixSemanticdb.revision,
    scalacOptions ++=
      (CrossVersion.partialVersion(scalaVersion.value) match {
        case Some((2, 12)) => Seq("-Xlint:unused")
        case Some((2, 13)) => Seq("-Wunused")
        case _ => Seq("-Wunused:all", "-Yretain-trees")
      }) ++
        (CrossVersion.partialVersion(scalaVersion.value) match {
          case Some((2, _)) => Seq("-Ypatmat-exhaust-depth", "40", "-P:semanticdb:synthetics:on")
          case _ => Seq.empty
        }) ++ Seq(
          "-deprecation",
          "-feature"
        )
  )

// sbt-web and Play support sbt 2 only in milestone releases so far
def sbtWebVersion(scalaBinaryVersion: String): String =
  if (scalaBinaryVersion == "2.12") "1.5.8" else "1.6.0-M4"

def scriptedPlayVersion(scalaBinaryVersion: String): String =
  if (scalaBinaryVersion == "2.12") "3.0.0" else "3.1.0-M9"

lazy val sbtPlaySwagger = project.in(file("sbtPlugin"))
  .enablePlugins(GitBranchPrompt)
  .enablePlugins(CiReleasePlugin)
  .settings(
    publish / skip := false,
    Publish.coreSettings,
    addSbtPlugin("com.github.sbt" % "sbt-native-packager" % "1.11.7" % Provided),
    libraryDependencies += Defaults.sbtPluginExtra(
      "com.github.sbt" % "sbt-web" % sbtWebVersion(scalaBinaryVersion.value) % Provided,
      (pluginCrossBuild / sbtBinaryVersion).value,
      scalaBinaryVersion.value
    ),
    addSbtPlugin("com.github.sbt" % "sbt2-compat" % "0.1.0")
  )
  .enablePlugins(BuildInfoPlugin, SbtPlugin)
  .settings(
    buildInfoKeys := Seq[BuildInfoKey](name, version),
    buildInfoPackage := "com.iheart.playSwagger",
    name := "sbt-play-swagger",
    description := "sbt plugin for play swagger spec generation",
    scalaVersion := scalaV,
    crossScalaVersions := Seq(scalaV, sbt2ScalaV),
    pluginCrossBuild / sbtVersion := {
      scalaBinaryVersion.value match {
        case "2.12" => "1.11.7"
        case _ => "2.0.0"
      }
    },
    scriptedSbt := {
      scalaBinaryVersion.value match {
        case "2.12" => "1.13.0"
        case _ => sbtVersion.value
      }
    },
    scriptedLaunchOpts := {
      scriptedLaunchOpts.value ++
        Seq(
          "-Xmx1024M",
          "-Dplugin.version=" + version.value,
          "-Dplay.version=" + scriptedPlayVersion(scalaBinaryVersion.value)
        )
    },
    scriptedBufferLog := false,
    semanticdbEnabled := true,
    semanticdbVersion := scalafixSemanticdb.revision,
    scalacOptions ++=
      (CrossVersion.partialVersion(scalaVersion.value) match {
        case Some((2, _)) =>
          Seq("-Xlint:unused", "-Ypatmat-exhaust-depth", "40", "-P:semanticdb:synthetics:on")
        case _ => Seq("-Wunused:all")
      }) ++ Seq(
        "-deprecation",
        "-feature"
      )
  )
