import './main.css'
import Header from "./components/Header.tsx";
import Footer from "./components/Footer.tsx";

export default function App() {

    return (
        <>
            <Header />
            <main className="sg-content-width"></main>
            <Footer />
        </>
    )
}
