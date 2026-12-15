ThisBuild / sonatypeCredentialHost := "s01.oss.sonatype.org"
ThisBuild / sonatypeRepository := "https://s01.oss.sonatype.org/service/local"
ThisBuild / publishTo := {
  val centralSnapshots = "https://central.sonatype.com/repository/maven-snapshots/"
  if (isSnapshot.value) Some("central-snapshots" at centralSnapshots)
  else localStaging.value
}
ThisBuild / publish / skip := true
ThisBuild / scalafixDependencies ++= Seq(
  "com.sandinh" %% "scala-rewrites" % "1.1.0-M1",
  "net.pixiv" %% "scalafix-pixiv-rule" % "4.5.3",
  "com.github.xuwei-k" %% "scalafix-rules" % "0.6.32",
  "com.github.jatcwang" %% "scalafix-named-params" % "0.2.6"
)

ThisBuild / scalafixScalaBinaryVersion := CrossVersion.binaryScalaVersion(scalaVersion.value)

addCommandAlias(
  "publishForExample",
  ";set ThisBuild / version := \"0.0.1-EXAMPLE\"; +publishLocal"
)

lazy val scalaV = "2.12.21"

lazy val root = project.in(file("."))
  .aggregate(playSwagger, sbtPlaySwagger)
  .settings(
    sonatypeProfileName := "io.github.play-swagger",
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
        "org.scalameta" %% "scalameta" % "4.17.4",
        "net.steppschuh.markdowngenerator" % "markdowngenerator" % "1.3.1.1",
        "joda-time" % "joda-time" % "2.15.2" % Test,
        "com.google.errorprone" % "error_prone_annotations" % "2.53.0" % Test
      ) ++
      (CrossVersion.partialVersion(scalaVersion.value) match {
        case Some((3, _)) => Seq("org.scala-lang" %% "scala3-staging" % scalaVersion.value)
        case _ => Seq.empty
      }),
    libraryDependencySchemes += "org.scala-lang.modules" %% "scala-xml" % VersionScheme.Always,
    addCompilerPlugin("com.github.takezoe" %% "runtime-scaladoc-reader" % "1.1.0"),
    scalaVersion := scalaV,
    crossScalaVersions := Seq(scalaVersion.value, "2.13.18", "3.3.9"),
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

lazy val sbtPlaySwagger = project.in(file("sbtPlugin"))
  .enablePlugins(GitBranchPrompt)
  .enablePlugins(CiReleasePlugin)
  .settings(
    publish / skip := false,
    Publish.coreSettings,
    addSbtPlugin("com.github.sbt" % "sbt-native-packager" % "1.13.0" % Provided),
    addSbtPlugin("com.github.sbt" % "sbt-web" % "1.6.0-M4" % Provided),
    addSbtPlugin("com.github.sbt" % "sbt2-compat" % "0.2.0")
  )
  .enablePlugins(BuildInfoPlugin, SbtPlugin)
  .settings(
    buildInfoKeys := Seq[BuildInfoKey](name, version),
    buildInfoPackage := "com.iheart.playSwagger",
    name := "sbt-play-swagger",
    description := "sbt plugin for play swagger spec generation",
    sbtPlugin := true,
    scalaVersion := scalaV,
    crossScalaVersions := Seq(scalaV, "3.9.0"),
    pluginCrossBuild / sbtVersion := {
      scalaBinaryVersion.value match {
        case "2.12" => "1.10.2"
        case _ => "2.1.0"
      }
    },
    scriptedLaunchOpts := {
      scriptedLaunchOpts.value ++
        Seq(
          "-Xmx1024M",
          "-Dplugin.version=" + version.value,
          "-Dscripted.sbt2=" + (scalaBinaryVersion.value == "3")
        )
    },
    scriptedBufferLog := false,
    scriptedSbt := (pluginCrossBuild / sbtVersion).value,
    scriptedDependencies := Def.task(()).dependsOn(publishLocal).value,
    semanticdbEnabled := true,
    semanticdbVersion := scalafixSemanticdb.revision,
    scalacOptions ++= {
      val common = Seq("-deprecation", "-feature")
      CrossVersion.partialVersion(scalaVersion.value) match {
        case Some((2, _)) => Seq("-Xlint:unused", "-Ypatmat-exhaust-depth", "40", "-P:semanticdb:synthetics:on") ++
            common
        case _ => Seq("-Wunused:all", "-Yretain-trees") ++ common
      }
    }
  )
