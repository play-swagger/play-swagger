import sbt.Keys._
import sbt.{Def, _}

object Publish {

  val coreSettings: Seq[Def.Setting[?]] = Seq(
    organization := "io.github.play-swagger",
    licenses := Seq(License.Apache2),
    homepage := Some(uri("https://github.com/play-swagger/play-swagger")),
    scmInfo := Some(ScmInfo(
      uri("https://github.com/play-swagger/play-swagger"),
      "git@github.com:play-swagger/play-swagger.git"
    )),
    developers := List(
      Developer(
        "javakky",
        "Javakky",
        "javakky@pixiv.co.jp",
        uri("https://twitter.com/javakky_P/")
      )
    )
  )

}
