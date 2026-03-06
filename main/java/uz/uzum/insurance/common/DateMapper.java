package uz.uzum.insurance.common;

import org.mapstruct.Mapper;

import java.time.Instant;
import java.time.ZoneId;

@Mapper(componentModel = "spring")
public interface DateMapper {

    default String toDate(Instant instant) {
        if (instant == null) return null;
        return instant.atZone(ZoneId.of("Asia/Tashkent"))
                .toLocalDate()
                .toString();
    }
}

