import type {ReactNode} from "react";

export default function GraphOptions({children}: {children: ReactNode}) {
    return (
        <div className="sg-graph-options">
            {children}
        </div>
    );
}
