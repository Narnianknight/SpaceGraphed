import "/src/colors.css";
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
            <AstronautsInDomain width={width} height={width / 2} />
        </div>
    );
}
