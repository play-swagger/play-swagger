import sbtcompat.PluginCompat._

update / logLevel := sbt.Level.Warn

ThisBuild / scalaVersion := "2.13.18"

lazy val models = project.in(file("models"))

lazy val app = project.in(file("."))
  .enablePlugins(PlayScala, SwaggerPlugin)
  .dependsOn(models)
  .settings(
    name := "app",
    swaggerDomainNameSpaces := Seq("namespace1", "namespace2"),
    swaggerRoutesFile := "my-routes",
    TaskKey[Unit]("check") := Def.uncached {
      val result = IO.read(swaggerTarget.value / swaggerFileName.value)
      // defined in the models project
      assert(result.contains("\"namespace1.Artist\":{\"properties\":{\"name\""), result)
      assert(result.contains("\"namespace2.Track\":{\"properties\":{\"name\""), result)
    }
  )
