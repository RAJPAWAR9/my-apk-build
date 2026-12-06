(function(){if(window.__nm)return;if(!navigator.mediaSession){try{window.MediaMetadata=window.MediaMetadata||function(i){i=i||{};this.title=i.title||"";this.artist=i.artist||"";this.album=i.album||"";this.artwork=i.artwork||[]};Object.defineProperty(navigator,"mediaSession",{value:{metadata:null,playbackState:"none",setActionHandler:function(){},setPositionState:function(){}},configurable:true})}catch(e){}}var ms=navigator.mediaSession;if(!ms)return;window.__nm=1;
var H={},M=null,PS="none",PP={},LA=null,T=0,P=Object.getPrototypeOf(ms);
function D(n){return Object.getOwnPropertyDescriptor(P,n)||{}}
function art(){var a=M&&M.artwork;if(!a||!a.length)return"";var b=a[0];for(var i=0;i<a.length;i++){if((parseInt(a[i].sizes)||0)>(parseInt(b.sizes)||0))b=a[i]}return b.src||""}
function send(){clearTimeout(T);T=setTimeout(function(){try{var e=LA,tt=(M&&M.title)?M.title:(e?document.title:"");if(!tt)return;var pl=e?(!e.paused&&!e.ended):PS==="playing";var d=e&&isFinite(e.duration)?e.duration:(PP.duration||0),p=e?e.currentTime:(PP.position||0);
window.AndroidMedia&&window.AndroidMedia.update(JSON.stringify({t:tt,a:(M&&M.artist)||"",b:(M&&M.album)||"",i:art(),p:pl,pos:Math.round(p*1000),dur:Math.round((d||0)*1000)}))}catch(x){}},150)}
Object.defineProperty(ms,"metadata",{configurable:true,get:function(){return M},set:function(v){M=v;try{D("metadata").set.call(ms,v)}catch(e){}send()}});
Object.defineProperty(ms,"playbackState",{configurable:true,get:function(){return PS},set:function(v){PS=v;try{D("playbackState").set.call(ms,v)}catch(e){}send()}});
var sa=ms.setActionHandler.bind(ms);ms.setActionHandler=function(a,f){H[a]=f;try{sa(a,f)}catch(e){}};
var sp=ms.setPositionState&&ms.setPositionState.bind(ms);ms.setPositionState=function(s){PP=s||{};try{sp&&sp(s)}catch(e){}send()};
var pl=HTMLMediaElement.prototype.play;HTMLMediaElement.prototype.play=function(){if(!this.__nm){this.__nm=1;var s=this;["play","pause","seeked","loadedmetadata","durationchange","ended"].forEach(function(n){s.addEventListener(n,send)})}LA=this;return pl.apply(this,arguments)};
window.__nmAct=function(a,v){if(v<0)v=void 0;var f=H[a];try{if(f){f({action:a,seekTime:v,seekOffset:v})}else if(LA){if(a==="play")LA.play();else if(a==="pause")LA.pause();else if(a==="seekto"&&v!=null)LA.currentTime=v}}catch(e){}send()};
})();