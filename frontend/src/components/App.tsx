import "/src/styles/main.css";
import Header from "./Header.tsx";
import Footer from "./Footer.tsx";
import {BrowserRouter, Route, Routes} from "react-router-dom";
import AstronautsInDomain from "./graphs/AstronautsInDomain.tsx";
import Home from "./Home.tsx";
import {type SetStateAction, useEffect, useState} from "react";

export default function App() {

    const [countryCodeMap, setCountryCodeMap] = useState<Map<string, string>>(new Map());

    useEffect(() => {
        const resource: string = "/api/country-codes";
        fetch(resource)
            .then((response) => response.json())
            .then((countryCodes: SetStateAction<Map<string, string>>) => setCountryCodeMap(new Map(Object.entries(countryCodes))))
            .catch(console.error);
    }, []);

    return (
        <BrowserRouter>
            <Header />
            <main className="sg-content-width">
                <Routes>
                    <Route index element={<Home />}/>
                    <Route path={"astronauts"}>
                        <Route path=":station?" element={<AstronautsInDomain countryCodeMap={countryCodeMap}/>}/>
                    </Route>
                </Routes>
            </main>
            <Footer />
        </BrowserRouter>
    );
}
