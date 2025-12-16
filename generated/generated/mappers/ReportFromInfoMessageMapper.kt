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
    // asdfasdfqsalkdfjalskejrflqkwsjdf
    @Mapping(target = "name", source = "nest")
    @Mapping(target = "id", source = "nest.nestedMessageField1")
    override fun map(source: InfoMessage?): Report?
}
