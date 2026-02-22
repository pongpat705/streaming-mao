<script>
  import VideoPlayer from './lib/VideoPlayer.svelte';

  let videoSrc = "http://localhost:8080/video/sample"; // Default to our backend
</script>

<main>
  <h1>Vert.x 5 + Svelte 5 Video Stream</h1>

  <div class="card">
    <VideoPlayer src={videoSrc} />
  </div>

  <p class="read-the-docs">
    Streaming from {videoSrc}
  </p>
</main>

<style>
  main {
    text-align: center;
    padding: 2em;
    max-width: 1200px;
    margin: 0 auto;
  }

  h1 {
    color: #ff3e00;
    text-transform: uppercase;
    font-size: 2em;
    font-weight: 100;
  }

  .card {
    padding: 2em;
    border-radius: 8px;
    background-color: #f9f9f9;
    box-shadow: 0 4px 6px rgba(0,0,0,0.1);
  }

  .read-the-docs {
    color: #888;
    margin-top: 2em;
  }

  @media (min-width: 640px) {
    main {
      max-width: none;
    }
  }
</style>
