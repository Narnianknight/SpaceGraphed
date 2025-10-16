import DateXAxis from "../DateXAxis.tsx";
import YAxis from "../YAxis.tsx";
import {useMemo, useState} from "react";

import {scaleLinear, scaleTime, select, zoom, ZoomTransform, type D3ZoomEvent} from "d3";

export type Segment = {
    renderRange: string[];
    dateRange: string[];
    name: string;
    citizenship: string,
    mission: string,
    index: number;
}

export default function AstronautsInDomain({width, height, domain}:
        {
           width: number,
           height: number,
           domain: {
               rangeMaximum: number;
               data: Segment[];
           }
       }) {

    const margin = { top: 20, right: 20, bottom: 40, left: 40 };
    const rangeTop = domain.rangeMaximum * 1.1;
    const [zoomTransform, setZoomTransform] = useState(new ZoomTransform(1, 1, 1));

    const baseXScale = useMemo(() => {
        return scaleTime()
            .domain([new Date(domain.data[0].renderRange[0]), new Date(domain.data[domain.data.length - 1].renderRange[1])])
            .range([margin.left, width - margin.right]);
    }, [domain.data, margin.left, margin.right, width]);

    const xScale = useMemo(() => {
        return zoomTransform.rescaleX(baseXScale);
    }, [baseXScale, zoomTransform]);

    const yScale = scaleLinear().domain([0, rangeTop]).range([height - margin.bottom, margin.top]);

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
        return "var(--sg-country-" + d.citizenship.toLowerCase() + ")";
    }

    function handleZoom(e: D3ZoomEvent<SVGSVGElement, unknown>): void {
        setZoomTransform(e.transform);
    }

    function formatDate(dateString: string): string {
        const date = new Date(dateString);
        const pad = (n: number) => n.toString().padStart(2, "0");
        return date.getUTCFullYear() +
            "-" + pad(date.getUTCMonth() + 1) +
            "-" + pad(date.getUTCDate()) +
            " " + pad(date.getUTCHours()) +
            ":" + pad(date.getUTCMinutes()) +
            ":" + pad(date.getUTCSeconds());
    }
    const one: number = yScale(rangeTop - 1) - margin.top;

    const extent: [[number, number], [number, number]] = [[margin.left, margin.top], [width - margin.right, height - margin.bottom]];

    select<SVGSVGElement, unknown>(".sg-graph").call(zoom<SVGSVGElement, unknown>()
        .scaleExtent([1, 10])
        .translateExtent(extent)
        .extent(extent)
        .on("zoom", handleZoom));

    select(".sg-graph-content")
        .selectAll("rect")
        .data(domain.data)
        .join("rect")
        .attr("x", scaleDate)
        .attr("y", scaleQuantity)
        .attr("width", segmentDuration)
        .attr("height", one)
        .style("fill", colorScale)
        .append("title")
        .text(d => d.name + "\n" +
            d.citizenship + "\n" +
            d.mission + "\n" +
            formatDate(d.dateRange[0]) + " - " + formatDate(d.dateRange[1]) + "\n" +
            ((new Date(d.dateRange[1]).getTime() - new Date(d.dateRange[0]).getTime()) / 86400000).toFixed(3) + " days"
        );

    return (
        <svg className="sg-graph" width={width} height={height} xmlns="http://www.w3.org/2000/svg">
            <defs>
                <clipPath id="content-clip">
                    <rect x={margin.left} y={margin.top} width={width - margin.left - margin.right} height={height - margin.top - margin.bottom}/>
                </clipPath>
            </defs>
            <g clipPath="url(#content-clip)">
                <g className="sg-graph-content"/>
            </g>
            <DateXAxis margin={margin} height={height} scale={xScale} />
            <YAxis margin={margin} scale={yScale}/>
        </svg>
    );
}
