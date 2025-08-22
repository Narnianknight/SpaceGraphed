import "./main.css";
import Header from "./components/Header.tsx";
import Footer from "./components/Footer.tsx";
import SVGContainer from "./components/SVGContainer.tsx";

export default function App() {

    return (
        <>
            <Header />
            <main className="sg-content-width">
                <h1>Number of astronauts on the ISS</h1>
                <SVGContainer />
            </main>
            <Footer />
        </>
    );
}
