import "/src/styles/colors.css";
import {type ReactNode, useEffect, useRef} from "react";

export default function SVGContainer({children, setWidth}: {children: ReactNode, setWidth: (newWidth: number) => void}) {

    const containerRef = useRef<HTMLDivElement>(null);

    useEffect(() => {
        const container: HTMLDivElement | null = containerRef.current;
        if (!container) return;

        const observer = new ResizeObserver((entries: ResizeObserverEntry[]) => {
            for (const entry of entries) {
                const newWidth: number = entry.contentRect.width;
                setWidth(newWidth);
            }
        });

        observer.observe(container);
        return (): void => observer.disconnect();
    }, [setWidth]);

    return (
        <div ref={containerRef}>
            {children}
        </div>
    );
}
