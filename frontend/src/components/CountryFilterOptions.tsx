import {ResetButton} from "./ResetButton.tsx";

export default function CountryFilterOptions({countryCodeMap, countryCodes, activeCountryCodes, setActiveCountryCodes, reset}:
{
    countryCodeMap: Map<string, string>
    countryCodes: Set<string>
    activeCountryCodes: Map<string, boolean>
    setActiveCountryCodes: (newReverseState: Map<string, boolean>) => void
    reset: (state: boolean) => void
}) {

    function toggleCountryCode(countryCode: string): void {
        let codes: Map<string, boolean> = structuredClone(activeCountryCodes);
        codes.set(countryCode, !activeCountryCodes.get(countryCode));
        setActiveCountryCodes(codes);
    }

    return (
        <div className="sg-country-filter-options">
            {Array.from(countryCodes).sort().map((countryCode) => {
                return (
                    <button className={`sg-country-filter-option${activeCountryCodes.get(countryCode) ? " active" : ""}`} key={countryCode} onClick={() => toggleCountryCode(countryCode)}>
                        <span className="sg-country-filter-option-swatch" style={{backgroundColor: `var(--sg-country-${countryCode.toLowerCase()})`}}/>
                        <span className="sg-country-filter-option-label">{countryCodeMap.get(countryCode)}</span>
                    </button>
                );
            })}
            <ResetButton reset={reset} activeCountryCodes={activeCountryCodes}/>
        </div>
    );
}