import {ReverseButton} from "./ReverseButton.tsx";

export type Select = {
    name: string
    label: string
    options: Option[]
    defaultValue: string
    setValue: (newValue: string) => void
    reverseState?: {
        isReversed: boolean
        setReversed: (newReverseState: boolean) => void
    }
}

export type Option = {
    value: string
    name: string
}

export default function SelectOptions({selects = []}: {selects: Select[]}) {
    return (
        <div className="sg-select-options">
            {selects.map((select: Select) => {
                return (
                    <div className="sg-option-select" key={select.name}>
                        <span>
                            <label htmlFor={select.name}>{select.label}</label>
                            <select id={select.name} name={select.name} defaultValue={select.defaultValue} onChange={e => select.setValue(e.target.value)}>
                                {select.options.map((option: Option) => {
                                    return (
                                        <option value={option.value} key={option.value}>{option.name}</option>
                                    );
                                })}
                            </select>
                        </span>
                        {select.reverseState != undefined && <ReverseButton reverseState={select.reverseState}/>}
                    </div>
                );
            })}
        </div>
    );
}
