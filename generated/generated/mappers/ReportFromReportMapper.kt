package generated.mappers

import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.springframework.stereotype.Component
@Mapper(componentModel = "spring")
@Component
interface ReportFromReportMapper : ImmutableMapper<Report, Report> {
    // asdfasdfasdf
    @Mapping(target = "id", source = "id")
    // asdfasdfasdf
    @Mapping(target = "name", source = "name")
    override fun map(source: Report?): Report?
}
