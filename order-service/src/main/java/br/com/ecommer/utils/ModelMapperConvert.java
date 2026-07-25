package br.com.ecommer.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.lang.reflect.Constructor;
import java.lang.reflect.RecordComponent;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ModelMapperConvert<T> {

    private final ModelMapper modelMapper;
    private final ObjectMapper objectMapper;

    public ModelMapperConvert() {
        this.modelMapper = new ModelMapper();
        this.objectMapper = new ObjectMapper().findAndRegisterModules();
    }

    // ModelMapper's default strategy needs a no-arg constructor + setters, which records don't have.
    // Records are mapped via their canonical constructor instead; anything else still goes through ModelMapper.
    public T convertObject(Object source, Class<T> destination) {
        if (destination.isRecord()) {
            return convertToRecord(source, destination);
        }
        return modelMapper.map(source, destination);
    }

    public List<T> convertList(List<?> objects, Class<T> destination) {
        return objects.stream().map(source -> convertObject(source, destination))
                .collect(Collectors.toList());
    }

    public String writeValueAsString(T source) throws JsonProcessingException {
        return objectMapper.writeValueAsString(source);
    }

    private T convertToRecord(Object source, Class<T> destination) {
        try {
            RecordComponent[] components = destination.getRecordComponents();
            Class<?>[] paramTypes = new Class<?>[components.length];
            Object[] args = new Object[components.length];
            for (int i = 0; i < components.length; i++) {
                paramTypes[i] = components[i].getType();
                args[i] = source.getClass().getMethod(components[i].getName()).invoke(source);
            }
            Constructor<T> canonicalConstructor = destination.getDeclaredConstructor(paramTypes);
            return canonicalConstructor.newInstance(args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(
                    "Failed to map " + source.getClass().getSimpleName() + " to record " + destination.getSimpleName(), e);
        }
    }
}