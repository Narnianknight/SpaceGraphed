import "/src/main.css"
import {useRef, useEffect} from "react";
import {axisLeft, select, type ScaleLinear} from "d3";

export default function YAxis({margin, boundsWidth, boundsHeight, scale}:
        {
            margin: { top: number, right: number, bottom: number, left: number }
            boundsWidth: number,
            boundsHeight: number,
            scale: ScaleLinear<number, number>
        }) {
    const axesRef = useRef(null);

    const xScale = scale;

    useEffect(() => {
        const svgElement = select(axesRef.current);
        svgElement.selectAll("*").remove();
        const xAxisGenerator = axisLeft(xScale);
        svgElement
            .append("g")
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
