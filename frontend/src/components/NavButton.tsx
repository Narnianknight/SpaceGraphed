import {NavLink} from "react-router-dom";
import NavDropdown from "./NavDropdown.tsx";

export default function NavButton({name, location, links = []}: {name: string, location: string, links?: {name: string, location: string}[]}) {
    const anchorName: string = `--${location.replace("/", "-")}`;

    return (
        <div className="sg-nav-dropdown-container">
            <div className="sg-nav-dropdown" style={links[0] && {anchorName: anchorName}}>
                <NavLink className="sg-nav-link" to={location}>{name}</NavLink>
                {links[0] && <NavDropdown links={links} anchor={anchorName}/>}
            </div>
        </div>
    );
}