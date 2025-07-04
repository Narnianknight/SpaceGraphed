import "/src/main.css"
import {useRef, useEffect, useMemo} from "react";
import {axisBottom, select, scaleTime} from "d3";

export default function DateXAxis({width, height, dateRange}: {width: number, height: number, dateRange: [Date, Date]}) {
    const axesRef = useRef(null);

    const MARGIN = { top: 20, right: 20, bottom: 40, left: 40 };
    const boundsWidth = width - MARGIN.right - MARGIN.left;
    const boundsHeight = height - MARGIN.top - MARGIN.bottom;

    const xScale = useMemo(() => {
        return scaleTime().domain(dateRange).range([0, boundsWidth]);
    }, [boundsWidth, dateRange]);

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
            transform={`translate(${MARGIN.left}, ${MARGIN.top})`}
        />
    );
}