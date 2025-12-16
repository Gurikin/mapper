package generated.mappers

import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.springframework.stereotype.Component
@Mapper(
    componentModel = "spring",
    uses = [
        stringFromNestedMessageDtoMapper
    ]
)
@Component
interface ReportFromInfoMessageMapper : ImmutableMapper<InfoMessage, Report> {
    @Mapping(target = "name", source = "nest.nestedMessageField2")
    // Доп маппинг
    @Mapping(target = "id", source = "nest.nestedMessageField1")
    @Mapping(target = "name", source = "nest")
    override fun map(source: InfoMessage?): Report?
}
