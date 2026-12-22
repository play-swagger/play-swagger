package com.iheart.sbtPlaySwagger

import java.io.File

import sbt.Keys._
import sbt._

private[sbtPlaySwagger] object SwaggerClasspath {

  /** Classpath of the application, in the form expected by `ScalaRun#run` */
  val application: Def.Initialize[Task[Seq[File]]] = Def.task {
    (Runtime / fullClasspath).value.map(_.data)
  }

  def fromFiles(files: Seq[File]): Seq[File] = files
}
