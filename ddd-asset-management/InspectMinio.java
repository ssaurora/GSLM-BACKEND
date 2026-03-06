import io.minio.MinioAsyncClient;
import java.lang.reflect.Method;

public class InspectMinio {
    public static void main(String[] args) {
        System.out.println("Methods in MinioAsyncClient containing 'Multipart':");
        for (Method m : MinioAsyncClient.class.getMethods()) {
            if (m.getName().contains("Multipart")) {
                System.out.println(m);
            }
        }
    }
}
