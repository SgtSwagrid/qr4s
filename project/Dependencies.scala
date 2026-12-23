import sbt.*
import sbt.Keys.*

object Dependencies:

  object V:

    val laminar = "18.0.0-M5"
    val munit   = "1.3.7"
    val zxing   = "3.6.0"

  /** [Laminar](https://laminar.dev), which `qr4s-laminar` draws with. JS only. */
  lazy val laminar = libraryDependencies += "com.raquo" %% "laminar" % V.laminar

  lazy val munit = libraryDependencies ++=
    Seq("org.scalameta" %% "munit" % V.munit % Test)

  /** [ZXing](https://github.com/zxing/zxing), to test against. JVM only. */
  lazy val zxing = libraryDependencies +=
    "com.google.zxing" % "core" % V.zxing % Test
