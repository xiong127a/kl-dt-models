package com.zb.kl.busi.digitaltwin.dto;


import com.zb.kl.kldtcommons.types.DataType;

import java.util.Objects;

/**
 *
 *
 *
 * @author wangxy
 * @since 2023-11-21
 */
public class DigitalTwinProperty {

    /**
     * key
     */
    private String prop;

    /**
     *  dataType
     */
    private DataType dataType;

    /**
     * value
     */
    private String value;

    public DigitalTwinProperty() {
    }

    public DigitalTwinProperty(String prop, DataType dataType, String value) {
        this.prop = prop;
        this.dataType = dataType;
        this.value = value;
    }

    /**
     * getter method
     *
     * @return the prop
     * @see DigitalTwinProperty#prop
     */
    public String getProp() {
        return prop;
    }

    /**
     * setter method
     *
     * @param prop the prop to set
     * @see DigitalTwinProperty#prop
     */
    public void setProp(String prop) {
        this.prop = prop;
    }

    /**
     * getter method
     *
     * @return the value
     * @see DigitalTwinProperty#value
     */
    public String getValue() {
        return value;
    }

    /**
     * setter method
     *
     * @param value the value to set
     * @see DigitalTwinProperty#value
     */
    public void setValue(String value) {
        this.value = value;
    }

    public DataType getDataType() {
        return dataType;
    }

    public void setDataType(DataType dataType) {
        this.dataType = dataType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        DigitalTwinProperty property = (DigitalTwinProperty) o;
        return Objects.equals(prop, property.prop)
                && Objects.equals(value, property.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(prop, value);
    }

    @Override
    public String toString() {
        return "DigitalTwinProperty{"
                + "prop='" + prop + '\''
                + ", dataType=" + dataType
                + ", value='" + value + '\''
                + '}';
    }

}
