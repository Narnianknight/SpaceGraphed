export function ResetButton({reset, activeCountryCodes}: {reset: (state: boolean) => void, activeCountryCodes: Map<string, boolean>}) {
    return (
        <button className={"sg-country-filter-reset"}
                onClick={() => reset(Array.from(activeCountryCodes.values()).includes(false))}
                title="Reset country filter">
            <svg width="100%" height="100%" viewBox="0 0 100 100">
                <path className="sg-country-filter-reset-icon" d="
                M 50 5
                C 25.14719 5 5 25.14719 5 50
                  5 74.85281 25.14719 95 50 95
                  72.52569 95 93.09828 77.94082 94.90159 53
                  94.90159 51.25058 93.41406 50 92 50
                h -6
                c -1.89482 0 -3.08587 1.45816 -3.08587 3
                  0 9.1127 -3.60778 14.3627 -9.57961 20.33452
                C 67.3627 79.30635 59.1127 83 50 83
                  31.7746 83 17 68.2254 17 50
                  17 31.7746 31.7746 17 50 17
                c 8.75203 0 17.1455 3.47725 23.33398 9.66602
                l -5.60313 5.60399
                c -0.4914 0.44817 -1.31563 1.73831 -0.67947 3.28393
                  0.63616 1.54562 2.08544 1.87006 2.77581 1.87006
                l 16.74897 0
                c 3.31371 0 6 -2.68629 6 -6
                V 14.6671
                c 0 -1.41446 -0.92715 -2.42827 -2.00189 -2.82909
                  -0.83057 -0.30976 -2.15993 -0.25173 -3.11944 0.70777
                l -5.63454 5.63391
                C 73.38097 9.74061 61.93485 5 50 5
                Z"/>
            </svg>
        </button>
    );
}
