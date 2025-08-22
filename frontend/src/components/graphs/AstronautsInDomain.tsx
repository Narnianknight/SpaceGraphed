import DateXAxis from "../DateXAxis.tsx";
import YAxis from "../YAxis.tsx";
import {useMemo} from "react";

import {scaleLinear, scaleTime, select} from "d3";
import ISS from './ISS.json';

type Segment = {
    renderRange: string[];
    dateRange: string[];
    name: string;
    citizenship: string,
    index: number;
}

export default function AstronautsInDomain({width, height}:
{
    width: number,
    height: number
}) {

    const margin = { top: 20, right: 20, bottom: 40, left: 40 };
    const boundsWidth = width - margin.right - margin.left;
    const boundsHeight = height - margin.top - margin.bottom;

    const xScale = useMemo(() => {
        return scaleTime().domain([new Date(ISS[0].renderRange[0]), new Date(ISS[ISS.length - 1].renderRange[1])]).range([0, boundsWidth]);
    }, [boundsWidth]);

    const yScale = useMemo(() => {
        return scaleLinear().domain([0, 3]).range([boundsHeight, 0]);
    }, [boundsHeight]);

    function scaleDate(d: Segment): number {
        return xScale(new Date(d.renderRange[0]));
    }

    function scaleQuantity(d: Segment): number {
        return yScale(d.index);
    }

    function segmentDuration(d: Segment): number {
        return xScale(new Date(d.renderRange[1])) - xScale(new Date(d.renderRange[0]));
    }

    function colorScale(d: Segment): string {
        return "var(--sg-country-" + d.citizenship.toLowerCase();
    }

    function formatDate(dateString: string): string {
        const date = new Date(dateString);
        const pad = (n: number) => n.toString().padStart(2, "0");

        return date.getUTCFullYear() +
        "-" + pad(date.getUTCMonth() + 1) +
        "-" + pad(date.getUTCDate()) +
        " " + pad(date.getUTCHours()) +
        ":" + pad(date.getUTCMinutes()) +
        ":" + pad(date.getUTCSeconds())
    }

    const one = yScale(3 - 1);

    select(".sg-graph-content")
        .selectAll("rect")
        .data(ISS)
        .join("rect")
        .attr("x", scaleDate)
        .attr("y", scaleQuantity)
        .attr("width", segmentDuration)
        .attr("height", one)
        .style("fill", colorScale)
        .append("title")
        .text(d => d.name + "\n" +
            d.citizenship + "\n" +
            formatDate(d.dateRange[0]) + " - " + formatDate(d.dateRange[1]) + "\n" +
            ((new Date(d.dateRange[1]).getTime() - new Date(d.dateRange[0]).getTime()) / 86400000).toFixed(3) + " days"
        );

    return (
        <svg className="sg-graph" width={width} height={height} xmlns="http://www.w3.org/2000/svg">
            <g className="sg-graph-content" transform={`translate(${margin.left}, ${margin.top})`}/>
            <DateXAxis margin={margin} boundsWidth={boundsWidth} boundsHeight={boundsHeight} scale={xScale} />
            <YAxis margin={margin} boundsWidth={boundsWidth} boundsHeight={boundsHeight} scale={yScale}/>
        </svg>
    );
}
