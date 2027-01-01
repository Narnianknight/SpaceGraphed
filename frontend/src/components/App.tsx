import "/src/styles/main.css";
import {type SetStateAction, useEffect, useState} from "react";
import {BrowserRouter, Route, Routes} from "react-router-dom";
import {QueryClient, QueryClientProvider} from "@tanstack/react-query";
import Header from "./Header.tsx";
import Footer from "./Footer.tsx";
import HomePage from "./HomePage.tsx";
import AstronautsInDomainQuery from "./graphs/AstronautsInDomainQuery.tsx";
import AboutPage from "./AboutPage.tsx";
import PageNotFound from "./PageNotFound.tsx";

export const API_PREFIX = import.meta.env.VITE_API_PREFIX;

const queryClient = new QueryClient();
declare global {
    interface Window {
        __TANSTACK_QUERY_CLIENT__:
            import('@tanstack/query-core').QueryClient
    }
}
window.__TANSTACK_QUERY_CLIENT__ = queryClient // Dev tools

export default function App() {

    const [countryCodeMap, setCountryCodeMap] = useState<Map<string, string>>(new Map());

    useEffect(() => {
        const resource: string = `${API_PREFIX}/country-codes`;
        fetch(resource)
            .then((response) => response.json())
            .then((countryCodes: SetStateAction<Map<string, string>>) => setCountryCodeMap(new Map(Object.entries(countryCodes))))
            .catch(console.error);
    }, []);

    return (
        <QueryClientProvider client={queryClient}>
            <BrowserRouter>
                <Header />
                <main className="sg-content-width">
                    <Routes>
                        <Route index element={<HomePage />}/>
                        <Route path={"astronauts"}>
                            <Route path=":station?" element={<AstronautsInDomainQuery countryCodeMap={countryCodeMap}/>}/>
                        </Route>
                        <Route path="about" element={<AboutPage />}/>
                        <Route path="*" element={<PageNotFound />}/>
                    </Routes>
                </main>
                <Footer />
            </BrowserRouter>
        </QueryClientProvider>
    );
}
