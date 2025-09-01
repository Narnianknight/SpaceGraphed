import {useRef, useEffect} from "react";
import {axisLeft, select, type ScaleLinear} from "d3";

export default function YAxis({margin, scale}:
        {
            margin: { top: number, right: number, bottom: number, left: number }
            scale: ScaleLinear<number, number>
        }) {
    const axesRef = useRef(null);

    useEffect(() => {
        const svgElement = select(axesRef.current);
        svgElement.selectAll("*").remove();
        svgElement
            .append("g")
            .call(axisLeft(scale));
    }, [scale]);

    return (
        <g
            className="sg-graph-yaxis"
            ref={axesRef}
            transform={`translate(${margin.left}, 0)`}
        />
    );
}
