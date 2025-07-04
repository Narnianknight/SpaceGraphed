import "/src/main.css"

export default function Header() {
    return(
        <header>
            <div className="sg-header-container sg-content-width">
                <a className="sg-title" href="/">Space Graphed</a>
                <nav className="sg-nav">
                    <a className="sg-nav-link" href="/">Three</a>
                    <a className="sg-nav-link" href="/">Test</a>
                    <a className="sg-nav-link" href="/">Items</a>
                </nav>
            </div>
        </header>
    );
}
