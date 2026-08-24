import DateXAxis from "../DateXAxis.tsx";
import YAxis from "../YAxis.tsx";
import {useEffect, useEffectEvent, useMemo, useState} from "react";

import {
    scaleLinear,
    scaleTime,
    select,
    zoom,
    zoomIdentity,
    ZoomTransform,
    type D3ZoomEvent,
    type ScaleTime,
    type ScaleLinear
} from "d3";
import {useParams} from "react-router-dom";
import GraphOptions from "../GraphOptions.tsx";
import SelectOptions from "../SelectOptions.tsx";
import SVGContainer from "../SVGContainer.tsx";

export type AstronautGraph = {
    title: string
    domainMinimum: string
    domainMaximum: string
    rangeMaximum: number
    data: SectionStack[]
}

export type SectionStack = {
    renderRange: string[]
    sections: Section[]
}

export type Section = {
    dateRange: string[]
    name: string
    citizenship: string
    station?: string
    mission: string
    flightRank: number
}

const MILLIS_IN_YEAR: number = 31557600000;

export default function AstronautsInDomain({countryCodes}: {countryCodes: Map<string, string>}) {

    function scaleDate(d: SectionStack): number {
        return xScale(new Date(d.renderRange[0]));
    }

    function sectionDuration(d: SectionStack): number {
        return xScale(new Date(d.renderRange[1])) - xScale(new Date(d.renderRange[0]));
    }

    function colorScale(d: Section): string {
        return `var(--sg-country-${d.citizenship.toLowerCase()})`;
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

    function parent(nodes: SVGRectElement[] | ArrayLike<SVGRectElement>, i: number): SectionStack {
        return select(nodes[i].parentNode as SVGGElement).datum() as SectionStack;
    }

    const {station} = useParams();

    const [graph, setGraph] = useState<AstronautGraph>({title: "", domainMinimum: "", domainMaximum: "", rangeMaximum: 0, data: [{renderRange: [], sections: []}]}); // Stop complaining about being possibly undefined
    const [ordering, setOrdering] = useState("flight-order");
    const [isReversed, setReversed] = useState(false);

    const sortedGraph: AstronautGraph = useMemo(() => {
        function sortByFlightOrder(a: Section, b: Section) {
            if (a.dateRange[0] < b.dateRange[0]) {
                return -1;
            } else if (a.dateRange[0] > b.dateRange[0]) {
                return 1;
            } else {
                return a.flightRank - b.flightRank;
            }
        }

        function sortByCountry(a: Section, b: Section) {
            const aCountry = countryCodes.get(a.citizenship);
            const bCountry = countryCodes.get(b.citizenship);
            return aCountry != undefined && bCountry != undefined ? bCountry.localeCompare(aCountry) : b.citizenship.localeCompare(a.citizenship);
        }

        let sortedGraphA: AstronautGraph = structuredClone(graph);

        sortedGraphA.data.forEach((stack: SectionStack) => {
            let compareFunction: (a: Section, b: Section) => number;
            switch(ordering) {
                case "country":
                    compareFunction = sortByCountry;
                    break;
                case "flight-order":
                default:
                    compareFunction = sortByFlightOrder;
            }

            stack.sections.sort(compareFunction)
            if (isReversed) stack.sections.reverse();
        });

        return sortedGraphA;
    }, [graph, ordering, isReversed]);

    useEffect(() => {
        let resource: string = "/api/astronauts";
        if (station != null) {
            resource += `/${station}`;
        }
        fetch(resource)
            .then((response) => response.json())
            .then((graph: AstronautGraph) => {
                setGraph(graph);
                resetZoom();
            })
            .catch(console.error);
    }, [station]);

    const [width, setWidth] = useState<number>(0);
    const height: number = useMemo(() => {
        return width / 2;
    }, [width]);
    const [zoomTransform, setZoomTransform] = useState<ZoomTransform>(new ZoomTransform(1, 1, 1));
    const margin = { top: 16, right: 16, bottom: 32, left: 32 };
    const rangeTop: number = sortedGraph.rangeMaximum * 1.1;

    const baseXScale: ScaleTime<number, number> = useMemo(() => {
        return scaleTime()
            .domain([new Date(sortedGraph.domainMinimum), new Date(sortedGraph.domainMaximum)])
            .range([margin.left, width - margin.right]);
    }, [sortedGraph.domainMinimum, sortedGraph.domainMaximum, margin.left, margin.right, width]);

    const xScale: ScaleTime<number, number> = useMemo(() => {
        return zoomTransform.rescaleX(baseXScale);
    }, [baseXScale, zoomTransform]);

    const yScale: ScaleLinear<number, number> = scaleLinear().domain([0, rangeTop]).range([height - margin.bottom, margin.top]);

    const one: number = yScale(rangeTop - 1) - margin.top;

    const maxZoom = useMemo(() => {
        // Maximum zoom is three months
        return 4 * (new Date(sortedGraph.domainMaximum).getTime() - new Date(sortedGraph.domainMinimum).getTime()) / MILLIS_IN_YEAR;
    }, [sortedGraph.domainMinimum, sortedGraph.domainMaximum]);

    const extent: [[number, number], [number, number]] = [[margin.left, margin.top], [width - margin.right, height - margin.bottom]];

    const zoomBehavior = zoom<SVGSVGElement, unknown>()
        .scaleExtent([1, maxZoom])
        .translateExtent(extent)
        .extent(extent)
        .on("zoom", handleZoom);

    select<SVGSVGElement, unknown>(".sg-graph").call(zoomBehavior);

    const resetZoom = useEffectEvent(() => {
        select<SVGSVGElement, unknown>(".sg-graph").call(zoomBehavior.transform, zoomIdentity);
    });

    const stacks = select(".sg-graph-content")
        .selectAll<SVGGElement, SectionStack>(".sg-section-stack")
        .data(sortedGraph.data)
        .join("g")
        .attr("class", "sg-section-stack");

    stacks
        .selectAll<SVGRectElement, Section>("rect")
        .data(d => d.sections)
        .join("rect")
        .attr("x", (_d, i, nodes) => scaleDate(parent(nodes, i)))
        .attr("y", (_d, i) => yScale(i + 1))
        .attr("width", (_d, i, nodes) => sectionDuration(parent(nodes, i)))
        .attr("height", one)
        .attr("class", d => d.name)
        .style("fill", colorScale)
        .selectAll("title")
        .data(d => [d])
        .join("title")
        .text(d => `${d.name}\n` +
            `${countryCodes.get(d.citizenship)}\n` +
            (station == null && d.station != undefined ? `${d.station}\n` : "") +
            `${d.mission}\n` +
            (station == null ? "Launch: " : "Docked: ") + `${formatDate(d.dateRange[0])}\n` +
            (station == null ? "Landing: " : "Undocked: ") + `${formatDate(d.dateRange[1])}\n` +
            `${((new Date(d.dateRange[1]).getTime() - new Date(d.dateRange[0]).getTime()) / 86400000).toFixed(3)} days`
        );

    return (
        <>
            <title>{`${sortedGraph.title} | Space Graphed`}</title>
            <h1>{sortedGraph.title}</h1>
            <SVGContainer setWidth={setWidth}>
                <svg className="sg-graph" width={width} height={height} xmlns="http://www.w3.org/2000/svg">
                    <defs>
                        <clipPath id="content-clip">
                            <rect x={margin.left} y={margin.top} width={width - margin.left - margin.right} height={height - margin.top - margin.bottom}/>
                        </clipPath>
                    </defs>
                    <g clipPath="url(#content-clip)">
                        <g className="sg-graph-content"/>
                    </g>
                    <DateXAxis margin={margin} height={height} scale={xScale}/>
                    <YAxis margin={margin} scale={yScale}/>
                </svg>
            </SVGContainer>
            <GraphOptions>
                <SelectOptions selects={[{
                    name: "ordering",
                    label: "Order By:",
                    options: [
                        {value: "flight-order", name: "Flight order"},
                        {value: "country", name: "Country"}
                    ],
                    defaultValue: ordering,
                    setValue: setOrdering,
                    reverseState: {
                        isReversed: isReversed,
                        setReversed: setReversed
                    }
                }]}/>
            </GraphOptions>
        </>
    );
}
