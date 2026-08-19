import {NavLink} from "react-router-dom";

export default function NavDropdown({links = [], anchorName}: {links: {name: string, location: string}[], anchorName: string}) {
    return (
        <div className="sg-nav-dropdown-content" style={{positionAnchor: anchorName}}>
            {links.map((link: {name: string, location: string}) => {
                return (<NavLink className="sg-nav-dropdown-link" to={link.location} key={link.location}>{link.name}</NavLink>);
            })}
        </div>
    );
}