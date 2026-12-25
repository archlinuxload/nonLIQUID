<script lang="ts">
    const idBase = `lb-logo-${Math.random().toString(36).slice(2, 9)}`;
    const bannerGradientId = `${idBase}-banner`;
    const bannerTextGradientId = `${idBase}-banner-text`;

    const anniversary = (new Date()).getFullYear() - 2016;
</script>

<div class="animated-logo">
    <svg
            class="logo-svg"
            xmlns="http://www.w3.org/2000/svg"
            width="300"
            height="98"
            viewBox="0 0 300 98"
            role="img"
            aria-label="NonLiquid logo"
    >
        <defs>
            <linearGradient id={bannerGradientId} gradientUnits="userSpaceOnUse" spreadMethod="repeat"
                            x1="48" y1="16" x2="372" y2="164">
                <stop offset="0%" stop-color="#4677ff"/>
                <stop offset="50%" stop-color="#fc4130"/>
                <stop offset="100%" stop-color="#4677ff"/>
                <animateTransform
                        attributeName="gradientTransform"
                        type="translate"
                        dur="9.1s"
                        repeatCount="indefinite"
                        calcMode="linear"
                        values="0 0; 324 148"
                />
            </linearGradient>

            <linearGradient id={bannerTextGradientId} gradientUnits="userSpaceOnUse" spreadMethod="repeat"
                            x1="72" y1="34" x2="324" y2="149">
                <stop offset="0%" stop-color="#dbe6ff"/>
                <stop offset="50%" stop-color="#ffd4cf"/>
                <stop offset="100%" stop-color="#dbe6ff"/>
                <animateTransform
                        attributeName="gradientTransform"
                        type="translate"
                        dur="7s"
                        repeatCount="indefinite"
                        calcMode="linear"
                        values="0 0; 252 115"
                />
            </linearGradient>
        </defs>

        <g fill="#fff">
            <image href="img/menu/icon-nonliquid.svg" x="10" y="17" width="64" height="64"/>
            <text x="88" y="65" fill={`url(#${bannerTextGradientId})`}
                  font-family="Inter, Segoe UI, Arial, sans-serif" font-size="50" font-weight="700"
                  letter-spacing="-1">nonLIQUID</text>
        </g>

    </svg>

    <div class="divider"></div>

    <div class="message">
        <div>Thank you for <span>{anniversary} Years</span></div>
        <div>of nonLIQUID!</div>
    </div>
</div>

<style>
    .animated-logo {
        display: flex;
        column-gap: 30px;
    }

    .logo-svg {
        display: block;
        width: 261.263px;
        height: 98px;
        flex: 0 0 auto;
        overflow: visible;
    }

    .divider {
        background-color: white;
        width: 2px;
        flex: 1;
    }

    .message {
        color: white;
        font-size: 25px;
        font-weight: 500;
        line-height: 40px;
        justify-content: center;
        display: flex;
        flex-direction: column;

        span {
            color: #EFBF04;
            font-weight: 600;
        }
    }
</style>
