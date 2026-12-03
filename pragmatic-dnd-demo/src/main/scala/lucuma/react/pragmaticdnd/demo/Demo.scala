// Copyright (c) 2016-2026 Association of Universities for Research in Astronomy, Inc. (AURA)
// For license information see LICENSE or https://opensource.org/licenses/BSD-3-Clause

package lucuma.react.pragmaticdnd.demo

import cats.Eq
import cats.syntax.eq.*
import japgolly.scalajs.react.*
import japgolly.scalajs.react.vdom.html_<^.*
import lucuma.react.pragmaticdnd.*
import monocle.Focus
import monocle.Lens
import org.scalajs.dom

import scala.scalajs.js

import js.annotation.*

@JSExportTopLevel("Demo")
object Demo:

  @JSExport
  def main(): Unit = {

    val container = Option(dom.document.getElementById("root")).getOrElse {
      val elem = dom.document.createElement("div")
      elem.id = "root"
      dom.document.body.appendChild(elem)
      elem
    }

    val DraggableStyle = TagMod(
      ^.width           := "100px",
      ^.height          := "50px",
      ^.margin          := "10px",
      ^.padding         := "10px",
      ^.backgroundColor := "#4CAF50",
      ^.color           := "white",
      ^.textAlign       := "center",
      ^.cursor          := "move"
    )

    val DropTargetStyle = TagMod(
      ^.width           := "220px",
      ^.height          := "100px",
      ^.margin          := "10px",
      ^.padding         := "10px",
      ^.backgroundColor := "#f1f1f1",
      ^.color           := "#333",
      ^.textAlign       := "center",
      ^.border          := "2px dashed #ccc"
    )

    type StateType = (Option[Int], Option[Int])
    type LensType  = Lens[StateType, Option[Int]]

    val first: LensType  = Focus[(Option[Int], Option[Int])](_._1)
    val second: LensType = Focus[(Option[Int], Option[Int])](_._2)

    given Eq[LensType] = Eq.fromUniversalEquals

    val HighlightStyle = TagMod(^.backgroundColor := "#c8e6c9", ^.borderColor := "#4CAF50")

    val PreviewStyle = TagMod(
      ^.padding         := "4px 8px",
      ^.backgroundColor := "#E53935",
      ^.color           := "white",
      ^.fontSize        := "12px",
      ^.borderRadius    := "4px"
    )

    // With `showEdges` targets show the closest edge, which needs `dragOver` refreshed on every drag.
    val App = ScalaFnComponent[Boolean]: showEdges =>
      for
        dropped <- useState[StateType]((None, None))
        preview <- useDragPreview[Int, LensType](
                     DragPreview.Offset.PointerOutsideOfPreview("16px", "8px")
                   )
        scope   <- useDragAndDropScope[Int, LensType](
                     onGenerateDragPreview = preview.onGenerateDragPreview,
                     onDrop = payload =>
                       if payload.location.current.dropTargets.length === 0 then Callback.empty
                       else
                         dropped.modState: current =>
                           val lens = payload.location.current.dropTargets(0).data
                           lens.replace(Some(payload.source.data))(current)
                     ,
                     dragOverUpdates =
                       if showEdges then DragOverUpdates.OnDrag
                       else DragOverUpdates.OnDropTargetChange
                   )
      yield
        def dropTarget(label: String, lens: LensType): VdomNode =
          <.div(
            DropTargetStyle,
            ^.position.relative,
            HighlightStyle.when(!showEdges && scope.isDraggingOver(lens))
          )(
            label,
            <.br,
            lens.get(dropped.value).map(i => s"You dropped #$i HERE!"),
            scope
              .dragOverWhere((_, target) => showEdges && target === lens)
              .flatMap(_.extractClosestEdge)
              .map(edge => BoxDropIndicator(edge, gap = CssSize("4px")))
          ).dropTarget(getData =
            args => if showEdges then Data(lens).attachClosestEdge(args, Axes.All.edges) else lens
          )

        scope.context(
          <.div(
            <.div(^.margin := "10px", if showEdges then "Closest edge" else "Highlight"),
            preview.render(i => <.div(PreviewStyle, s"Dragging #$i")),
            <.div(DraggableStyle, "DRAG ME").draggable(getInitialData = _ => 1),
            <.div(DraggableStyle, "OR ME").draggable(getInitialData = _ => 2),
            dropTarget("DROP HERE", first),
            dropTarget("OR HERE", second)
          )
        )

    ReactDOMClient
      .createRoot(container)
      .render:
        <.div(^.display.flex)(App(false), App(true))
  }
