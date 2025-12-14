package generated.mappers

import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.springframework.stereotype.Component

@Mapper(componentModel = "spring")
@Component
interface ReportFromInfoMessageMapper : ImmutableMapper<InfoMessage, Report> {
    // add mapping
    @Mapping(target = "name", source = "nest")
    @Mapping(target = "id", source = "code")
    override fun map(source: InfoMessage?): Report?
}
