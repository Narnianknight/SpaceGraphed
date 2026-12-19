import NavButton from "./NavButton.tsx";
import {NavLink} from "react-router-dom";

export default function Header() {
    return(
        <header>
            <div id="sg-header-container" className="sg-content-width">
                <NavLink id="sg-title" to="/">Space Graphed</NavLink>
                <nav id="sg-nav">
                    <NavButton name="Astronauts in orbit" location="astronauts" links={[
                        {name: "Salyut 1", location: "astronauts/salyut-1"},
                        {name: "Skylab", location: "astronauts/skylab"},
                        {name: "Salyut 3", location: "astronauts/salyut-3"},
                        {name: "Salyut 4", location: "astronauts/salyut-4"},
                        {name: "Salyut 5", location: "astronauts/salyut-5"},
                        {name: "Salyut 6", location: "astronauts/salyut-6"},
                        {name: "Salyut 7", location: "astronauts/salyut-7"},
                        {name: "Mir", location: "astronauts/mir"},
                        {name: "International Space Station", location: "astronauts/iss"},
                        {name: "Tiangong 1", location: "astronauts/tiangong-1"},
                        {name: "Tiangong 2", location: "astronauts/tiangong-2"},
                        {name: "Tiangong Space Station", location: "astronauts/tiangong"}
                    ]}/>
                    <NavButton name="About" location="about"/>
                </nav>
            </div>
        </header>
    );
}
