import {NavLink} from "react-router-dom";

export default function AboutPage() {
    return (
        <>
            <title>About | Space Graphed</title>
            <h1>About</h1>
            <p>
                Space Graphed is what it sounds like—space, graphed.
                This project started because I wondered <NavLink className="sg-text-link" to="/astronauts/iss">how many people were on the ISS</NavLink> at a time throughout the years.
                I couldn't find a graph to my liking, so I decided to make my own.
            </p>
            <p>
                The underlying data used in the graphs comes from the marvellous <NavLink className="sg-text-link" to="https://planet4589.org/jcm/jcm.html">Jonathan McDowell</NavLink>.
                His <NavLink className="sg-text-link" to="https://planet4589.org/space/index.html">General Catalog of Artificial Space Objects</NavLink> contains perhaps the most exhaustive database of all things spaceflight there is.
                The meticulous attention to minutia is what makes this possible.
                If you like these graphs, you will surely enjoy McDowell's <NavLink className="sg-text-link" to="https://planet4589.org/space/stats/index.html">collection of statistics</NavLink> as well.
            </p>
            <p>
                Please send errors or other feedback to spacegraphed@gmail.com
            </p>
        </>
    );
}
