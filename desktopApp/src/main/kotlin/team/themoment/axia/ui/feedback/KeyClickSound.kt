package team.themoment.axia.ui.feedback

import androidx.compose.ui.platform.SoundEffect
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withContext
import javax.sound.sampled.AudioSystem

/** Compose가 클릭을 확정했을 때만 호출한다. 믹서와 클립은 창의 수명 동안 한 코루틴이 소유한다. */
internal class KeyClickSound : SoundEffect {
    private val clicks = Channel<Unit>(Channel.CONFLATED)

    override fun playClickSound() {
        clicks.trySend(Unit)
    }

    suspend fun run() {
        try {
            withContext(Dispatchers.IO) {
                val sample = checkNotNull(KeyClickSound::class.java.getResource("/audio/key-click.wav"))
                AudioSystem.getClip().use { clip ->
                    AudioSystem.getAudioInputStream(sample).use(clip::open)
                    for (click in clicks) {
                        clip.stop()
                        clip.framePosition = 0
                        clip.start()
                    }
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            System
                .getLogger(KeyClickSound::class.java.name)
                .log(System.Logger.Level.WARNING, "버튼 효과음을 재생할 수 없습니다.", error)
        } finally {
            clicks.close()
        }
    }
}
