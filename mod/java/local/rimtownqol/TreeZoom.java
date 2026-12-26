package local.rimtownqol;

/** Zoom of the research tree inside the Thaumonomicon's frame. Implemented on Thaumcraft's screen by TreeZoomMixin. */
public interface TreeZoom {
    double MIN = 0.5, MAX = 3, STEP = 0.25;

    /** Applies the configured zoom, keeping the place under this point of the screen where it is. */
    void rimtownqol$zoomAt(double x, double y);
}
