import {useEffect, useState} from "react";

type Rectangle = {
    x: number
    fill: string
}

const rects: Rectangle[] = [
    {
        x: 0,
        fill: "#da291c",
    },
    {
        x: 35,
        fill: "#3c3b6e",
    },
    {
        x: 70,
        fill: "#ffff00",
    },
]

export default function Loading() {

    useEffect(() => {
        const id = setInterval(update, 1000);
        return () => clearInterval(id);
    }, [])

    const [heights, setHeights] = useState<number[]>([70, 100, 40]);

    const update = () =>
        setHeights(h => h.map((_v, i) => h[(i + 1) % h.length]));

    return (
        <div className="sg-loading">
            <svg
                width="5rem"
                height="5rem"
                viewBox="0 0 100 100"
                version="1.1"
                xmlns="http://www.w3.org/2000/svg">
                <g transform="translate(0 100) scale(1, -1)">
                    {rects.map((r: Rectangle, i: number) => (
                        <rect
                            key={i}
                            x={r.x}
                            y={0}
                            width={30}
                            height={heights[i]}
                            fill={r.fill}
                            style={{ transition: "height 800ms" }}
                        />
                    ))}
                </g>
            </svg>
        </div>
    );
};
