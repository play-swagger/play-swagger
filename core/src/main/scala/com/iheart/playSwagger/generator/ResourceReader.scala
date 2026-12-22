package com.iheart.playSwagger.generator

import java.io.{IOException, InputStream}
import java.net.URL

import scala.io.Source
import scala.util.{Failure, Try}

object ResourceReader {

  /**
    * Finds a resource, resolving `.` and `..` in its path first.
    * Class loaders only resolve those for directories, `./swagger/foo.yml` is never found inside a jar.
    */
  def find(resource: String)(implicit cl: ClassLoader): Option[URL] =
    Option(cl.getResource(normalize(resource)))

  private def normalize(resource: String): String =
    resource.split("/", -1).foldLeft(Vector.empty[String]) {
      case (path, ".") => path
      case (path, "..") if path.lastOption.exists(_ != "..") => path.init
      case (path, segment) => path :+ segment
    }.mkString("/")

  def read(resource: String)(implicit cl: ClassLoader): Try[List[String]] = {
    val r = cl.getResourceAsStream(normalize(resource))
    if (r != null) {
      read(r)
    } else {
      Failure(new IOException(s"Failed to find resource '$resource'"))
    }
  }

  def read(stream: InputStream): Try[List[String]] = Try {
    Source.fromInputStream(stream).getLines().toList
  }

}
