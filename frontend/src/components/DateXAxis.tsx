import {useRef, useEffect} from "react";
import {axisBottom, select, type ScaleTime} from "d3";

export default function DateXAxis({margin, height, scale}:
        {
            margin: { top: number, right: number, bottom: number, left: number }
            height: number,
            scale: ScaleTime<number, number>
        }) {
    const axesRef = useRef(null);

    useEffect(() => {
        const svgElement = select(axesRef.current);
        svgElement.selectAll("*").remove();
        svgElement
            .append("g")
            .call(axisBottom(scale));
    }, [scale]);

    return (
        <g
            className="sg-graph-xaxis"
            ref={axesRef}
            transform={`translate(0, ${height - margin.bottom})`}
        />
    );
}
