import {useRef, useEffect} from "react";
import {axisBottom, select, type ScaleTime} from "d3";

export default function DateXAxis({margin, boundsWidth, boundsHeight, scale}:
        {
            margin: { top: number, right: number, bottom: number, left: number }
            boundsWidth: number,
            boundsHeight: number,
            scale: ScaleTime<number, number>
        }) {
    const axesRef = useRef(null);

    const xScale = scale;

    useEffect(() => {
        const svgElement = select(axesRef.current);
        svgElement.selectAll("*").remove();
        const xAxisGenerator = axisBottom(xScale);
        svgElement
            .append("g")
            .attr("transform", "translate(0," + boundsHeight + ")")
            .call(xAxisGenerator);
    }, [xScale, boundsHeight]);

    return (
        <g
            width={boundsWidth}
            height={boundsHeight}
            ref={axesRef}
            transform={`translate(${margin.left}, ${margin.top})`}
        />
    );
}
