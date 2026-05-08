import "/src/colors.css";
import {useEffect, useRef, useState} from "react";
import AstronautsInDomain, {type SectionStack} from "./graphs/AstronautsInDomain.tsx";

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

    const [domain, setDomain] = useState<{
        domainMinimum: string;
        domainMaximum: string;
        rangeMaximum: number;
        data: SectionStack[];
    }>();

    useEffect(() => {
        fetch("/astronauts/iss")
            .then((response) => response.json())
            .then((data: {
                domainMinimum: string;
                domainMaximum: string;
                rangeMaximum: number;
                data: SectionStack[];
            }) => setDomain(data))
            .catch(console.error);
    }, []);

    return (
        <div ref={containerRef}>
            {domain && <AstronautsInDomain width={width} height={width / 2} domain={domain}/>}
        </div>
    );
}
