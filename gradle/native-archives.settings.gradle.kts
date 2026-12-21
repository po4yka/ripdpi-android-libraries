import java.io.File

val nativeArchives = providers.gradleProperty("ripdpi.nativeAarDir")

if (nativeArchives.isPresent) {
    require(File(nativeArchives.get()).isAbsolute) { "ripdpi.nativeAarDir must be an absolute path" }
}
dependencyResolutionManagement.repositories {
    exclusiveContent {
        forRepository {
            ivy {
                name = "RIPDPINative"
                url = file(nativeArchives.orNull ?: "native/aar").toURI()
                patternLayout { artifact("[artifact]-[revision].[ext]") }
                metadataSources { artifact() }
            }
        }
        filter { includeModule("com.poyka.ripdpi", "engine-native") }
    }
}
