import "/src/main.css"
import DateXAxis from "../DateXAxis.tsx";

export default function AstronautsInDomain({width, height}: {width: number, height: number}) {

    return (
        <svg className="sg-graph" width={width} height={height} xmlns="http://www.w3.org/2000/svg">
            <DateXAxis width={width} height={height} dateRange={[new Date(2024, 10, 3), new Date()]} />
        </svg>
    );
}