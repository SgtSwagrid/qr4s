package com.alecdorrington.qr4s.laminar

import com.alecdorrington.qr4s.{Correction, QrCode}
import com.raquo.laminar.api.L.*

/**
  * A [[QrCode]] as an inline SVG image for [[https://laminar.dev Laminar]],
  * quiet zone included, which a screen reader announces as an image by the
  * label it is given.
  *
  * The image has no size of its own: it scales to fit whatever box the page
  * gives it, through the class [[QrImage.className]]. Its dark modules take the
  * colour of the text around it unless given another, so `color` sets it, and
  * its light modules and quiet zone are white unless given another. Keep the
  * dark colour much darker than the light, as not every scanner reads an
  * inverted or low-contrast code.
  *
  * {{{
  * .qr4s-image {
  *   display: block;
  *   width: 12rem;
  *   color: #1C2333;
  * }
  * }}}
  *
  * No stylesheet is added to the page. The modules are drawn with crisp edges,
  * by the presentation attribute `shape-rendering`, which a stylesheet can
  * override.
  */
object QrImage:

  /** The class of every image, for a stylesheet to size and colour it by. */
  val className: String = "qr4s-image"

  /**
    * Draws a code.
    *
    * @param code
    *   The code to draw.
    *
    * @param label
    *   The accessible name of the image, such as `"QR code for example.com"`.
    *
    * @param dark
    *   The colour of the dark modules, in any SVG syntax.
    *
    * @param light
    *   The colour of the light modules and the quiet zone, which must be
    *   opaque.
    *
    * @return
    *   An `<svg>` element.
    */
  def apply
    (
      code: QrCode,
      label: String,
      dark: String = "currentColor",
      light: String = "#FFFFFF",
    )
    : SvgElement = image(label, dark, light)(
    svg.viewBox := viewBox(code),
    svg.d       := code.svgPath,
  )

  /**
    * Draws the code of a text, as [[QrCode.of]] encodes it.
    *
    * @param text
    *   The text to encode.
    *
    * @param label
    *   The accessible name of the image, such as `"QR code for example.com"`.
    *
    * @param correction
    *   The weakest level of error correction to use.
    *
    * @param dark
    *   The colour of the dark modules, in any SVG syntax.
    *
    * @param light
    *   The colour of the light modules and the quiet zone, which must be
    *   opaque.
    *
    * @return
    *   An `<svg>` element, or `None` when the text is too long for any code.
    */
  def of
    (
      text: String,
      label: String,
      correction: Correction = Correction.Medium,
      dark: String = "currentColor",
      light: String = "#FFFFFF",
    )
    : Option[SvgElement] = QrCode
    .of(text, correction)
    .map(apply(_, label, dark, light))

  /**
    * Draws the latest of a source's codes, redrawing as each arrives. The image
    * is blank, in its light colour, until the first code and while there is
    * none.
    *
    * @param codes
    *   The codes to draw, each replacing the last, or `None` for no code.
    *
    * @param label
    *   The accessible name of the image, such as `"QR code for example.com"`.
    *   Amend the element with `aria.label` to change it with the code.
    *
    * @param dark
    *   The colour of the dark modules, in any SVG syntax.
    *
    * @param light
    *   The colour of the light modules and the quiet zone, which must be
    *   opaque.
    *
    * @return
    *   An `<svg>` element.
    */
  def live
    (
      codes: Source[Option[QrCode]],
      label: String,
      dark: String = "currentColor",
      light: String = "#FFFFFF",
    )
    : SvgElement = image(label, dark, light)(
    svg.viewBox <-- codes.toObservable.map(_.fold(blank)(viewBox)),
    svg.d <-- codes.toObservable.map(_.fold("")(_.svgPath)),
  )

  /**
    * Draws the code of the latest of a source's texts, as [[QrCode.of]] encodes
    * it, redrawing as each arrives. The image is blank, in its light colour,
    * until the first text and while a text is too long for any code.
    *
    * @param texts
    *   The texts to encode, each replacing the last.
    *
    * @param label
    *   The accessible name of the image, such as `"QR code for example.com"`.
    *   Amend the element with `aria.label` to change it with the text.
    *
    * @param correction
    *   The weakest level of error correction to use.
    *
    * @param dark
    *   The colour of the dark modules, in any SVG syntax.
    *
    * @param light
    *   The colour of the light modules and the quiet zone, which must be
    *   opaque.
    *
    * @return
    *   An `<svg>` element.
    */
  def liveOf
    (
      texts: Source[String],
      label: String,
      correction: Correction = Correction.Medium,
      dark: String = "currentColor",
      light: String = "#FFFFFF",
    )
    : SvgElement = live(
    texts.toObservable.map(QrCode.of(_, correction)),
    label,
    dark,
    light,
  )

  /**
    * The box of a code and the quiet zone around it, with the code's top left
    * corner at the origin, as [[QrCode.svgPath]] has it.
    */
  private[laminar] def viewBox(code: QrCode): String = box(code.size)

  /** The box of no code: a quiet zone alone. */
  private[laminar] val blank: String = box(0)

  private def box(size: Int): String =
    val span = size + 2 * QrCode.quietZone
    s"$corner $corner $span $span"

  private def corner: Int = -QrCode.quietZone

  /**
    * The image of whichever code the given modifiers draw: its box upon the
    * image, its path upon the dark modules. It is blank until they do. The
    * light background fills the box whatever its size, so is the same for every
    * code.
    */
  private def image
    (label: String, dark: String, light: String)
    (
      box: Modifier[SvgElement],
      modules: Modifier[SvgElement],
    )
    : SvgElement = svg.svg(
    cls                := className,
    role               := "img",
    aria.label         := label,
    svg.shapeRendering := "crispEdges",
    svg.viewBox        := blank,
    box,
    svg.rect(
      svg.x      := corner.toString,
      svg.y      := corner.toString,
      svg.width  := "100%",
      svg.height := "100%",
      svg.fill   := light,
    ),
    svg.path(svg.fill := dark, modules),
  )
