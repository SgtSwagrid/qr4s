package com.alecdorrington.qr4s.laminar

import com.alecdorrington.qr4s.{Correction, QrCode}
import com.raquo.laminar.api.L.*
import munit.FunSuite
import org.scalajs.dom

class QrImageSuite extends FunSuite:

  private val link = "https://example.com/ab3de"

  private val code = QrCode.of(link).get

  private val label = "QR code for example.com"

  override def beforeEach(context: BeforeEach): Unit = FakeDom.install()

  test("an image is a labelled SVG image of its class, with crisp edges"):
    val image = QrImage(code, label).ref
    assertEquals(image.nodeName, "svg")
    assertEquals(image.getAttribute("role"), "img")
    assertEquals(
      image.getAttribute("aria-label"),
      label,
    )
    assertEquals(
      image.getAttribute("class"),
      QrImage.className,
    )
    assertEquals(
      image.getAttribute("shape-rendering"),
      "crispEdges",
    )

  test("an image has no size of its own, and its box holds the quiet zone"):
    val image = QrImage(code, label).ref
    val span  = code.size + 2 * QrCode.quietZone
    assertEquals(
      image.getAttribute("viewBox"),
      s"-4 -4 $span $span",
    )
    assertEquals(image.getAttribute("width"), null)
    assertEquals(image.getAttribute("height"), null)
    assertEquals(image.getAttribute("style"), null)

  test("the path is dark, as the text unless given, over all the box in light"):
    val List(paper, ink) = drawn(QrImage(code, label))
    assertEquals(attributes(paper), white("#FFFFFF"))
    assertEquals(
      attributes(ink),
      Map(
        "d"    -> code.svgPath,
        "fill" -> "currentColor",
      ),
    )
    val List(tinted, navy) = drawn(QrImage(code, label, "navy", "#EEF2FF"))
    assertEquals(attributes(tinted), white("#EEF2FF"))
    assertEquals(navy.getAttribute("fill"), "navy")

  test("a text is drawn as its code, and not at all when too long for any"):
    val strong = QrCode.of(link, Correction.High).get
    assertEquals(
      QrImage.of(link, label).map(path),
      Some(code.svgPath),
    )
    assertEquals(
      QrImage.of(link, label, Correction.High).map(path),
      Some(strong.svgPath),
    )
    assertEquals(QrImage.of("a" * 2332, label), None)

  test("a live image is blank until its first code, then redraws with each"):
    val codes  = Var(Option.empty[QrCode])
    val larger = QrCode.of(link * 4).get
    val image  = mounted(QrImage.live(codes, label))
    assertEquals(image.ref.getAttribute("role"), "img")
    assertEquals(
      image.ref.getAttribute("viewBox"),
      "-4 -4 8 8",
    )
    assertEquals(path(image), "")
    List(code, larger).foreach: next =>
      codes.set(Some(next))
      assertEquals(
        image.ref.getAttribute("viewBox"),
        QrImage.viewBox(next),
      )
      assertEquals(path(image), next.svgPath)
    codes.set(None)
    assertEquals(
      image.ref.getAttribute("viewBox"),
      "-4 -4 8 8",
    )
    assertEquals(path(image), "")

  test("a live image of texts redraws with each, blank for one too long"):
    val texts = Var(link)
    val image = mounted(QrImage.liveOf(texts, label, Correction.High))
    val first = QrCode.of(link, Correction.High).get
    assertEquals(
      image.ref.getAttribute("viewBox"),
      QrImage.viewBox(first),
    )
    assertEquals(path(image), first.svgPath)
    texts.set("a" * 2332)
    assertEquals(
      image.ref.getAttribute("viewBox"),
      "-4 -4 8 8",
    )
    assertEquals(path(image), "")

  /** The attributes of a background filling the box, whatever its size. */
  private def white(fill: String): Map[String, String] = Map(
    "x"      -> "-4",
    "y"      -> "-4",
    "width"  -> "100%",
    "height" -> "100%",
    "fill"   -> fill,
  )

  /** The elements of an image: its background, then its dark modules. */
  private def drawn(image: SvgElement): List[dom.Element] =
    val children = image.ref.childNodes.toList.map(_.asInstanceOf[dom.Element])
    assertEquals(
      children.map(_.nodeName),
      List("rect", "path"),
    )
    children

  private def path(image: SvgElement): String = drawn(image)
    .last
    .getAttribute("d")

  private def attributes(element: dom.Element): Map[String, String] = element
    .asInstanceOf[FakeDom.Node]
    .attributes
    .toMap

  /** Mounts an image in the document, which starts its subscriptions. */
  private def mounted(image: SvgElement): SvgElement =
    render(dom.document.body, image)
    image
