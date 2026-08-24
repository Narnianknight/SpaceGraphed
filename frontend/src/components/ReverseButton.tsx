export function ReverseButton({reverseState}: {reverseState: {isReversed: boolean, setReversed: (newReverseState: boolean) => void}}) {
    return (
        <button className={`sg-option-select-reverse${reverseState.isReversed ? " active" : ""}`}
                onClick={() => reverseState.setReversed(!reverseState.isReversed)}
                title="Reverse order">
            <svg width="100%" height="100%" viewBox="0 0 100 100">
                <path className="sg-option-select-reverse-icon" d="
                m 31.36396 95
                c 1.65685 0 3 -1.34315 3 -3
                V 25 l 8.48528 8.48528
                c 1.17157 1.17157 3.07107 1.17157 4.24264 0
                l 4.24264 -4.24264
                c 1.17157 -1.17157 1.17157 -3.07107 0 -4.24264
                L 32.6066 6.75736
                c -2.34315 -2.34315 -6.14214 -2.34315 -8.48528 0
                L 5.8786803 25
                c -1.17157 1.17157 -1.17157 3.07107 0 4.24264
                l 4.2426397 4.24264
                c 1.17157 1.17157 3.07107 1.17157 4.24264 0
                l 8 -8.48528 v 67
                c 0 1.65685 1.34315 3 3 3 z M 74.63604 5
                c 1.65685 0 3 1.34315 3 3
                V 75
                l 8.48528 -8.48528
                c 1.17157 -1.17157 3.07107 -1.17157 4.24264 0
                l 4.24264 4.24264
                c 1.17157 1.17157 1.17157 3.07107 0 4.24264
                L 75.87868 93.242639
                c -2.34315 2.343151 -6.14214 2.343151 -8.48528 0
                L 49.15076 75
                c -1.17157 -1.17157 -1.17157 -3.07107 0 -4.24264
                l 4.24264 -4.24264
                c 1.17157 -1.17157 3.07107 -1.17157 4.24264 0
                l 8 8.48528
                V 8
                c 0 -1.65685 1.34315 -3 3 -3
                z"/>
            </svg>
        </button>
    );
}
