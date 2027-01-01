import {useQuery} from "@tanstack/react-query";
import AstronautsInDomain from "./AstronautsInDomain.tsx";
import {useParams} from "react-router-dom";
import {useEffect, useState} from "react";
import {API_PREFIX} from "../App.tsx";
import PageNotFound from "../PageNotFound.tsx";
import Loading from "../Loading.tsx";

export default function AstronautsInDomainQuery({countryCodeMap}: {countryCodeMap: Map<string, string>}) {

    function setAllActiveCountryCodes(state: boolean): Map<string, boolean> {
        let codes: Map<string, boolean> = new Map();
        countryCodeMap.forEach((_name, code) => codes.set(code, state));
        return codes;
    }

    const [ordering, setOrdering] = useState<string>("flight-order");
    const [isReversed, setReversed] = useState<boolean>(false);
    const [activeCountryCodes, setActiveCountryCodes] = useState<Map<string, boolean>>(() => setAllActiveCountryCodes(true));
    useEffect(() => {
        if (activeCountryCodes.size == 0) {
            setActiveCountryCodes(setAllActiveCountryCodes(true));
        }
    }, [countryCodeMap]);

    const {station} = useParams();

    const {data: graph, isPending, isError} = useQuery({ queryKey: [window.location.pathname], staleTime: 1000 * 60 * 60, gcTime: 1000 * 60 * 60, queryFn: async () => {
        const response = await fetch(`${API_PREFIX}${window.location.pathname}`);
        if (!response.ok) {
            throw new Error("Network response was not ok")
        }
        return await response.json();
    }});

    if (isPending) {
        return <Loading />;
    }

    if (isError) {
        return <PageNotFound />;
    }

    return (
        <AstronautsInDomain
            graph={graph}
            station={station}
            countryCodeMap={countryCodeMap}
            ordering={ordering}
            setOrdering={setOrdering}
            isReversed={isReversed}
            setReversed={setReversed}
            activeCountryCodes={activeCountryCodes}
            setActiveCountryCodes={setActiveCountryCodes}
            setAllActiveCountryCodes={setAllActiveCountryCodes}/>
    )
}
