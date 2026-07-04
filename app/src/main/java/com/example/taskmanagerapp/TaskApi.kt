import retrofit2.http.GET

interface TaskApi {
    @GET("posts")
    suspend fun getTasks(): List<PostResponse>
}
