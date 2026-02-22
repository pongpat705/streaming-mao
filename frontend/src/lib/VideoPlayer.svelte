<script>
    import { onMount, onDestroy } from 'svelte';

    // Props using $props rune
    let { src } = $props();

    // State using $state rune
    let videoElement = $state(null);
    let currentTime = $state(0);
    let duration = $state(0);
    let paused = $state(true);
    let volume = $state(1);
    let buffering = $state(false);

    // Effect to handle buffering state monitoring
    $effect(() => {
        if (videoElement) {
            const handleWaiting = () => { buffering = true; };
            const handlePlaying = () => { buffering = false; };
            const handleCanPlay = () => { buffering = false; };

            // Checking networkState periodically or on progress could be more accurate for slow net
            const checkNetwork = () => {
                if (videoElement.networkState === 2) { // NETWORK_LOADING
                    // If buffer is empty or very low?
                    // Usually waiting event covers it.
                }
            };

            videoElement.addEventListener('waiting', handleWaiting);
            videoElement.addEventListener('playing', handlePlaying);
            videoElement.addEventListener('canplay', handleCanPlay);

            return () => {
                videoElement.removeEventListener('waiting', handleWaiting);
                videoElement.removeEventListener('playing', handlePlaying);
                videoElement.removeEventListener('canplay', handleCanPlay);
            };
        }
    });

    function togglePlay() {
        if (videoElement.paused) {
            videoElement.play();
        } else {
            videoElement.pause();
        }
    }

    function seek(seconds) {
        if (videoElement) {
            videoElement.currentTime = seconds;
        }
    }

    function handleSeekInput(e) {
        seek(parseFloat(e.target.value));
    }

    function formatTime(seconds) {
        if (isNaN(seconds)) return "0:00";
        const mins = Math.floor(seconds / 60);
        const secs = Math.floor(seconds % 60);
        return `${mins}:${secs.toString().padStart(2, '0')}`;
    }
</script>

<div class="video-container">
    <!-- svelte-ignore a11y_media_has_caption -->
    <video
        bind:this={videoElement}
        bind:currentTime={currentTime}
        bind:duration={duration}
        bind:paused={paused}
        bind:volume={volume}
        src={src}
        crossorigin="anonymous"
    >
    </video>

    {#if buffering}
        <div class="loading-overlay">
            <div class="spinner"></div>
            Loading...
        </div>
    {/if}

    <div class="controls">
        <button onclick={togglePlay}>
            {paused ? 'Play' : 'Pause'}
        </button>

        <div class="progress-bar">
            <input
                type="range"
                min="0"
                max={duration || 100}
                value={currentTime}
                oninput={handleSeekInput}
            />
        </div>

        <div class="time-display">
            {formatTime(currentTime)} / {formatTime(duration)}
        </div>
    </div>
</div>

<style>
    .video-container {
        position: relative;
        max-width: 800px;
        width: 100%;
        margin: 0 auto;
        background: #000;
        aspect-ratio: 16/9;
        display: flex;
        flex-direction: column;
        justify-content: center;
    }

    video {
        width: 100%;
        height: 100%;
        display: block;
    }

    .loading-overlay {
        position: absolute;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        background: rgba(0,0,0,0.5);
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        color: white;
        pointer-events: none;
        z-index: 10;
    }

    .spinner {
        border: 4px solid rgba(255, 255, 255, 0.3);
        border-radius: 50%;
        border-top: 4px solid white;
        width: 40px;
        height: 40px;
        animation: spin 1s linear infinite;
        margin-bottom: 10px;
    }

    @keyframes spin {
        0% { transform: rotate(0deg); }
        100% { transform: rotate(360deg); }
    }

    .controls {
        position: absolute;
        bottom: 0;
        left: 0;
        width: 100%;
        background: rgba(0, 0, 0, 0.7);
        padding: 10px;
        display: flex;
        align-items: center;
        gap: 10px;
        box-sizing: border-box;
        z-index: 20;
    }

    .progress-bar {
        flex-grow: 1;
        display: flex;
        align-items: center;
    }

    input[type=range] {
        width: 100%;
        cursor: pointer;
    }

    .time-display {
        color: white;
        font-family: monospace;
        font-size: 14px;
        white-space: nowrap;
    }

    button {
        background: #fff;
        border: none;
        padding: 5px 10px;
        cursor: pointer;
        font-weight: bold;
        border-radius: 4px;
    }

    /* Responsive */
    @media (max-width: 600px) {
        .controls {
            flex-wrap: wrap;
        }
        .progress-bar {
            width: 100%;
            order: -1; /* Move progress bar above buttons on small screens */
            margin-bottom: 5px;
        }
    }
</style>
