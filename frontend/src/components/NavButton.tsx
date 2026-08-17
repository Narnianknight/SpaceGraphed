import {NavLink} from "react-router-dom";
import NavDropdown from "./NavDropdown.tsx";

export default function NavButton({name, location, links = []}: {name: string, location: string, links?: {name: string, location: string}[]}) {
    return (
        <div className="sg-nav-dropdown">
            <NavLink className="sg-nav-link" to={location}>{name}</NavLink>
            {links[0] && <NavDropdown links={links}/>}
        </div>
    );
}