package generated.mappers

import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.springframework.stereotype.Component
@Mapper(componentModel = "spring")
@Component
interface ReportFromNestedMessageDtoMapper : ImmutableMapper<NestedMessageDto, Report> {
    @Mapping(target = "id", source = "nestedMessageField1")
    @Mapping(target = "name", source = "nestedMessageField2")
    override fun map(source: NestedMessageDto?): Report?
}
