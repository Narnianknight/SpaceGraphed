import "./main.css";
import Header from "./components/Header.tsx";
import Footer from "./components/Footer.tsx";
import {Route, Routes} from "react-router-dom";
import AstronautsInDomain from "./components/graphs/AstronautsInDomain.tsx";

export default function App() {

    return (
        <>
            <Header />
            <main className="sg-content-width">
                <Routes>
                    <Route index element={null}/>
                    <Route path={"astronauts"}>
                        <Route path=":station?" element={<AstronautsInDomain />}/>
                    </Route>
                </Routes>
            </main>
            <Footer />
        </>
    );
}
