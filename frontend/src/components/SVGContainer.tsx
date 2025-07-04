import "/src/main.css"
import {useEffect, useRef, useState} from "react";
import AstronautsInDomain from "./graphs/AstronautsInDomain.tsx";

export default function SVGContainer() {
    const containerRef = useRef<HTMLDivElement>(null);
    const [width, setWidth] = useState(0);

    useEffect(() => {
        const container = containerRef.current;
        if (!container) return;

        const observer = new ResizeObserver((entries: ResizeObserverEntry[]) => {
            for (const entry of entries) {
                const newWidth: number = entry.contentRect.width;
                setWidth(newWidth);
            }
        });

        observer.observe(container);
        return () => observer.disconnect();
    }, []);

    return (
        <div ref={containerRef}>
            <AstronautsInDomain width={Math.floor(width)} height={Math.floor(width / 2)} />
        </div>
    );
}
