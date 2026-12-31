export default function Footer() {
    return(
        <>
            <footer>
                <div id="sg-footer-spacer"/>
                <div id="sg-footer-container" className="sg-content-width">
                    <span>&copy; {new Date().getFullYear()} Space Graphed</span>
                </div>
            </footer>
            <div id="sg-scroll-hack">
                <div className="sg-scroll-hack-wrapper"></div>
                <div className="sg-scroll-hack-wrapper"></div>
            </div>
        </>
    );
}
