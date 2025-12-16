package generated.mappers

import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.springframework.stereotype.Component

@Mapper(componentModel = "spring")
@Component
interface NestedMessageDtoFromNestedMessageDtoMapper : 
    ImmutableMapper<NestedMessageDto, NestedMessageDto> {

    
    @Mapping(target = "nest", source = "nest")
    override fun map(source: NestedMessageDto?): NestedMessageDto?
}
