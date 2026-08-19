import {useId} from "react";

export type Select = {
    name: string;
    label: string;
    options: Option[];
    defaultValue: string;
    setValue: (newValue: string) => void ;
}

export type Option = {
    value: string;
    name: string;
}

export default function SelectOptions({selects = []}: {selects: Select[]}) {
    return (
        <div className="sg-select-options">
            {selects.map((select: Select) => {
                const id = useId();

                return (
                    <div className="sg-option-select" key={select.name}>
                        <label className="sg-option-select-label" htmlFor={id}>{select.label}</label>
                        <select id={id} name={select.name} defaultValue={select.defaultValue} onChange={e => select.setValue(e.target.value)}>
                            {select.options.map((option: Option) => {
                                return (
                                    <option value={option.value} key={option.value}>{option.name}</option>
                                );
                            })}
                        </select>
                    </div>
                );
            })}
        </div>
    );
}
