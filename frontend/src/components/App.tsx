import "/src/styles/main.css";
import Header from "./Header.tsx";
import Footer from "./Footer.tsx";
import {BrowserRouter, Route, Routes} from "react-router-dom";
import AstronautsInDomain from "./graphs/AstronautsInDomain.tsx";
import Home from "./Home.tsx";

export default function App() {

    return (
        <BrowserRouter>
            <Header />
            <main className="sg-content-width">
                <Routes>
                    <Route index element={<Home />}/>
                    <Route path={"astronauts"}>
                        <Route path=":station?" element={<AstronautsInDomain />}/>
                    </Route>
                </Routes>
            </main>
            <Footer />
        </BrowserRouter>
    );
}
