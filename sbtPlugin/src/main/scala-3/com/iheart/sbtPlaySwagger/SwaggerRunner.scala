package com.iheart.sbtPlaySwagger

import java.io.File

import sbt.Keys._
import sbt._
import sbtcompat.PluginCompat._

private[sbtPlaySwagger] object SwaggerRunner {
  def classpath: Def.Initialize[Task[Seq[File]]] = Def.task {
    implicit val conv: xsbti.FileConverter = fileConverter.value
    // sbt 2's runtime internal classpath may package this project, which already depends on swagger.
    (Compile / products).value ++
      toFiles((Compile / internalDependencyClasspath).value ++ (Runtime / externalDependencyClasspath).value)
  }

  def run(runner: ScalaRun, mainClass: String, classpath: Seq[File], args: Seq[String], log: Logger): Unit =
    runner.run(mainClass, classpath.map(_.toPath), args, log).get
}
