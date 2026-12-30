/* Delaunator 5.0.1, (c) 2021 Mapbox, licence ISC */
!function(t,i){"object"==typeof exports&&"undefined"!=typeof module?module.exports=i():"function"==typeof define&&define.amd?define(i):(t="undefined"!=typeof globalThis?globalThis:t||self).Delaunator=i()}(this,(function(){"use strict";const t=11102230246251565e-32,i=134217729,s=(3+8*t)*t;function e(t,i,s,e,n){let h,r,l,o,a=i[0],f=e[0],c=0,u=0;f>a==f>-a?(h=a,a=i[++c]):(h=f,f=e[++u]);let _=0;if(c<t&&u<s)for(f>a==f>-a?(r=a+h,l=h-(r-a),a=i[++c]):(r=f+h,l=h-(r-f),f=e[++u]),h=r,0!==l&&(n[_++]=l);c<t&&u<s;)f>a==f>-a?(r=h+a,o=r-h,l=h-(r-o)+(a-o),a=i[++c]):(r=h+f,o=r-h,l=h-(r-o)+(f-o),f=e[++u]),h=r,0!==l&&(n[_++]=l);for(;c<t;)r=h+a,o=r-h,l=h-(r-o)+(a-o),a=i[++c],h=r,0!==l&&(n[_++]=l);for(;u<s;)r=h+f,o=r-h,l=h-(r-o)+(f-o),f=e[++u],h=r,0!==l&&(n[_++]=l);return 0===h&&0!==_||(n[_++]=h),_}function n(t){return new Float64Array(t)}const h=22204460492503146e-32,r=11093356479670487e-47,l=n(4),o=n(8),a=n(12),f=n(16),c=n(4);function u(t,n,u,_,d,g){const y=(n-g)*(u-d),w=(t-d)*(_-g),b=y-w,A=Math.abs(y+w);return Math.abs(b)>=33306690738754716e-32*A?b:-function(t,n,u,_,d,g,y){let w,b,A,k,M,p,x,S,T,z,U,m,K,L,v,F,P,E;const H=t-d,I=u-d,N=n-g,j=_-g;L=H*j,p=i*H,x=p-(p-H),S=H-x,p=i*j,T=p-(p-j),z=j-T,v=S*z-(L-x*T-S*T-x*z),F=N*I,p=i*N,x=p-(p-N),S=N-x,p=i*I,T=p-(p-I),z=I-T,P=S*z-(F-x*T-S*T-x*z),U=v-P,M=v-U,l[0]=v-(U+M)+(M-P),m=L+U,M=m-L,K=L-(m-M)+(U-M),U=K-F,M=K-U,l[1]=K-(U+M)+(M-F),E=m+U,M=E-m,l[2]=m-(E-M)+(U-M),l[3]=E;let q=function(t,i){let s=i[0];for(let e=1;e<t;e++)s+=i[e];return s}(4,l),D=h*y;if(q>=D||-q>=D)return q;if(M=t-H,w=t-(H+M)+(M-d),M=u-I,A=u-(I+M)+(M-d),M=n-N,b=n-(N+M)+(M-g),M=_-j,k=_-(j+M)+(M-g),0===w&&0===b&&0===A&&0===k)return q;if(D=r*y+s*Math.abs(q),q+=H*k+j*w-(N*A+I*b),q>=D||-q>=D)return q;L=w*j,p=i*w,x=p-(p-w),S=w-x,p=i*j,T=p-(p-j),z=j-T,v=S*z-(L-x*T-S*T-x*z),F=b*I,p=i*b,x=p-(p-b),S=b-x,p=i*I,T=p-(p-I),z=I-T,P=S*z-(F-x*T-S*T-x*z),U=v-P,M=v-U,c[0]=v-(U+M)+(M-P),m=L+U,M=m-L,K=L-(m-M)+(U-M),U=K-F,M=K-U,c[1]=K-(U+M)+(M-F),E=m+U,M=E-m,c[2]=m-(E-M)+(U-M),c[3]=E;const B=e(4,l,4,c,o);L=H*k,p=i*H,x=p-(p-H),S=H-x,p=i*k,T=p-(p-k),z=k-T,v=S*z-(L-x*T-S*T-x*z),F=N*A,p=i*N,x=p-(p-N),S=N-x,p=i*A,T=p-(p-A),z=A-T,P=S*z-(F-x*T-S*T-x*z),U=v-P,M=v-U,c[0]=v-(U+M)+(M-P),m=L+U,M=m-L,K=L-(m-M)+(U-M),U=K-F,M=K-U,c[1]=K-(U+M)+(M-F),E=m+U,M=E-m,c[2]=m-(E-M)+(U-M),c[3]=E;const C=e(B,o,4,c,a);L=w*k,p=i*w,x=p-(p-w),S=w-x,p=i*k,T=p-(p-k),z=k-T,v=S*z-(L-x*T-S*T-x*z),F=b*A,p=i*b,x=p-(p-b),S=b-x,p=i*A,T=p-(p-A),z=A-T,P=S*z-(F-x*T-S*T-x*z),U=v-P,M=v-U,c[0]=v-(U+M)+(M-P),m=L+U,M=m-L,K=L-(m-M)+(U-M),U=K-F,M=K-U,c[1]=K-(U+M)+(M-F),E=m+U,M=E-m,c[2]=m-(E-M)+(U-M),c[3]=E;const G=e(C,a,4,c,f);return f[G-1]}(t,n,u,_,d,g,A)}const _=Math.pow(2,-52),d=new Uint32Array(512);class g{static from(t,i=M,s=p){const e=t.length,n=new Float64Array(2*e);for(let h=0;h<e;h++){const e=t[h];n[2*h]=i(e),n[2*h+1]=s(e)}return new g(n)}constructor(t){const i=t.length>>1;if(i>0&&"number"!=typeof t[0])throw new Error("Expected coords to contain numbers.");this.coords=t;const s=Math.max(2*i-5,0);this._triangles=new Uint32Array(3*s),this._halfedges=new Int32Array(3*s),this._hashSize=Math.ceil(Math.sqrt(i)),this._hullPrev=new Uint32Array(i),this._hullNext=new Uint32Array(i),this._hullTri=new Uint32Array(i),this._hullHash=new Int32Array(this._hashSize),this._ids=new Uint32Array(i),this._dists=new Float64Array(i),this.update()}update(){const{coords:t,_hullPrev:i,_hullNext:s,_hullTri:e,_hullHash:n}=this,h=t.length>>1;let r=1/0,l=1/0,o=-1/0,a=-1/0;for(let i=0;i<h;i++){const s=t[2*i],e=t[2*i+1];s<r&&(r=s),e<l&&(l=e),s>o&&(o=s),e>a&&(a=e),this._ids[i]=i}const f=(r+o)/2,c=(l+a)/2;let d,g,w;for(let i=0,s=1/0;i<h;i++){const e=y(f,c,t[2*i],t[2*i+1]);e<s&&(d=i,s=e)}const k=t[2*d],M=t[2*d+1];for(let i=0,s=1/0;i<h;i++){if(i===d)continue;const e=y(k,M,t[2*i],t[2*i+1]);e<s&&e>0&&(g=i,s=e)}let p=t[2*g],x=t[2*g+1],S=1/0;for(let i=0;i<h;i++){if(i===d||i===g)continue;const s=b(k,M,p,x,t[2*i],t[2*i+1]);s<S&&(w=i,S=s)}let T=t[2*w],z=t[2*w+1];if(S===1/0){for(let i=0;i<h;i++)this._dists[i]=t[2*i]-t[0]||t[2*i+1]-t[1];A(this._ids,this._dists,0,h-1);const i=new Uint32Array(h);let s=0;for(let t=0,e=-1/0;t<h;t++){const n=this._ids[t],h=this._dists[n];h>e&&(i[s++]=n,e=h)}return this.hull=i.subarray(0,s),this.triangles=new Uint32Array(0),void(this.halfedges=new Uint32Array(0))}if(u(k,M,p,x,T,z)<0){const t=g,i=p,s=x;g=w,p=T,x=z,w=t,T=i,z=s}const U=function(t,i,s,e,n,h){const r=s-t,l=e-i,o=n-t,a=h-i,f=r*r+l*l,c=o*o+a*a,u=.5/(r*a-l*o);return{x:t+(a*f-l*c)*u,y:i+(r*c-o*f)*u}}(k,M,p,x,T,z);this._cx=U.x,this._cy=U.y;for(let i=0;i<h;i++)this._dists[i]=y(t[2*i],t[2*i+1],U.x,U.y);A(this._ids,this._dists,0,h-1),this._hullStart=d;let m=3;s[d]=i[w]=g,s[g]=i[d]=w,s[w]=i[g]=d,e[d]=0,e[g]=1,e[w]=2,n.fill(-1),n[this._hashKey(k,M)]=d,n[this._hashKey(p,x)]=g,n[this._hashKey(T,z)]=w,this.trianglesLen=0,this._addTriangle(d,g,w,-1,-1,-1);for(let h,r,l=0;l<this._ids.length;l++){const o=this._ids[l],a=t[2*o],f=t[2*o+1];if(l>0&&Math.abs(a-h)<=_&&Math.abs(f-r)<=_)continue;if(h=a,r=f,o===d||o===g||o===w)continue;let c=0;for(let t=0,i=this._hashKey(a,f);t<this._hashSize&&(c=n[(i+t)%this._hashSize],-1===c||c===s[c]);t++);c=i[c];let y,b=c;for(;y=s[b],u(a,f,t[2*b],t[2*b+1],t[2*y],t[2*y+1])>=0;)if(b=y,b===c){b=-1;break}if(-1===b)continue;let A=this._addTriangle(b,o,s[b],-1,-1,e[b]);e[o]=this._legalize(A+2),e[b]=A,m++;let k=s[b];for(;y=s[k],u(a,f,t[2*k],t[2*k+1],t[2*y],t[2*y+1])<0;)A=this._addTriangle(k,o,y,e[o],-1,e[k]),e[o]=this._legalize(A+2),s[k]=k,m--,k=y;if(b===c)for(;y=i[b],u(a,f,t[2*y],t[2*y+1],t[2*b],t[2*b+1])<0;)A=this._addTriangle(y,o,b,-1,e[b],e[y]),this._legalize(A+2),e[y]=A,s[b]=b,m--,b=y;this._hullStart=i[o]=b,s[b]=i[k]=o,s[o]=k,n[this._hashKey(a,f)]=o,n[this._hashKey(t[2*b],t[2*b+1])]=b}this.hull=new Uint32Array(m);for(let t=0,i=this._hullStart;t<m;t++)this.hull[t]=i,i=s[i];this.triangles=this._triangles.subarray(0,this.trianglesLen),this.halfedges=this._halfedges.subarray(0,this.trianglesLen)}_hashKey(t,i){return Math.floor(function(t,i){const s=t/(Math.abs(t)+Math.abs(i));return(i>0?3-s:1+s)/4}(t-this._cx,i-this._cy)*this._hashSize)%this._hashSize}_legalize(t){const{_triangles:i,_halfedges:s,coords:e}=this;let n=0,h=0;for(;;){const r=s[t],l=t-t%3;if(h=l+(t+2)%3,-1===r){if(0===n)break;t=d[--n];continue}const o=r-r%3,a=l+(t+1)%3,f=o+(r+2)%3,c=i[h],u=i[t],_=i[a],g=i[f];if(w(e[2*c],e[2*c+1],e[2*u],e[2*u+1],e[2*_],e[2*_+1],e[2*g],e[2*g+1])){i[t]=g,i[r]=c;const e=s[f];if(-1===e){let i=this._hullStart;do{if(this._hullTri[i]===f){this._hullTri[i]=t;break}i=this._hullPrev[i]}while(i!==this._hullStart)}this._link(t,e),this._link(r,s[h]),this._link(h,f);const l=o+(r+1)%3;n<d.length&&(d[n++]=l)}else{if(0===n)break;t=d[--n]}}return h}_link(t,i){this._halfedges[t]=i,-1!==i&&(this._halfedges[i]=t)}_addTriangle(t,i,s,e,n,h){const r=this.trianglesLen;return this._triangles[r]=t,this._triangles[r+1]=i,this._triangles[r+2]=s,this._link(r,e),this._link(r+1,n),this._link(r+2,h),this.trianglesLen+=3,r}}function y(t,i,s,e){const n=t-s,h=i-e;return n*n+h*h}function w(t,i,s,e,n,h,r,l){const o=t-r,a=i-l,f=s-r,c=e-l,u=n-r,_=h-l,d=f*f+c*c,g=u*u+_*_;return o*(c*g-d*_)-a*(f*g-d*u)+(o*o+a*a)*(f*_-c*u)<0}function b(t,i,s,e,n,h){const r=s-t,l=e-i,o=n-t,a=h-i,f=r*r+l*l,c=o*o+a*a,u=.5/(r*a-l*o),_=(a*f-l*c)*u,d=(r*c-o*f)*u;return _*_+d*d}function A(t,i,s,e){if(e-s<=20)for(let n=s+1;n<=e;n++){const e=t[n],h=i[e];let r=n-1;for(;r>=s&&i[t[r]]>h;)t[r+1]=t[r--];t[r+1]=e}else{let n=s+1,h=e;k(t,s+e>>1,n),i[t[s]]>i[t[e]]&&k(t,s,e),i[t[n]]>i[t[e]]&&k(t,n,e),i[t[s]]>i[t[n]]&&k(t,s,n);const r=t[n],l=i[r];for(;;){do{n++}while(i[t[n]]<l);do{h--}while(i[t[h]]>l);if(h<n)break;k(t,n,h)}t[s+1]=t[h],t[h]=r,e-n+1>=h-s?(A(t,i,n,e),A(t,i,s,h-1)):(A(t,i,s,h-1),A(t,i,n,e))}}function k(t,i,s){const e=t[i];t[i]=t[s],t[s]=e}function M(t){return t[0]}function p(t){return t[1]}return g}));

/* Matière sonore : moteur.
   Plaque mince à bord libre, éléments finis triangulaires de Kirchhoff (DKT),
   modes propres par Lanczos, puis synthèse modale. Aucune dépendance au DOM. */
'use strict';
const SR = 44100, AIR_RHO = 1.204, AIR_C = 343;

/* E : raideur dans le fil / en travers (Pa), G : cisaillement, rho : kg/m3,
   eta : perte interne (part qui suit la fréquence), a0 : perte fixe (1/s) */
const MATERIALS = {
  acier:    {E1:200e9, E2:200e9, nu:.29, rho:7850, eta:.00035, a0:.5},
  bronze:   {E1:105e9, E2:105e9, nu:.34, rho:8700, eta:.0005,  a0:.4},
  alu:      {E1:70e9,  E2:70e9,  nu:.33, rho:2700, eta:.0005,  a0:.6},
  verre:    {E1:70e9,  E2:70e9,  nu:.22, rho:2500, eta:.0013,  a0:1.2},
  ceramique:{E1:65e9,  E2:65e9,  nu:.20, rho:2350, eta:.0028,  a0:2},
  granit:   {E1:55e9,  E2:55e9,  nu:.24, rho:2650, eta:.005,   a0:3},
  ardoise:  {E1:90e9,  E2:90e9,  nu:.25, rho:2780, eta:.0032,  a0:2.5},
  glace:    {E1:9e9,   E2:9e9,   nu:.33, rho:917,  eta:.008,   a0:4},
  palissandre:{E1:16e9,E2:2.4e9, nu:.36, G:1.9e9, rho:850, eta:.0075, a0:3},
  epicea:   {E1:11.5e9,E2:.75e9, nu:.37, G:.75e9, rho:430, eta:.013,  a0:5},
  plexi:    {E1:3.3e9, E2:3.3e9, nu:.37, rho:1190, eta:.045,   a0:5},
  peau:     {E1:2.2e9, E2:2.2e9, nu:.35, rho:1000, eta:.035, a0:6},
  mylar:    {E1:4.5e9, E2:4.5e9, nu:.38, rho:1380, eta:.014, a0:3},
  caoutchouc:{E1:.08e9,E2:.08e9, nu:.48, rho:1150, eta:.11,    a0:8}
};

/* ---------- contour et maillage ---------- */

// Garde le plus gros morceau du masque (alpha 0..255)
function keepLargest(a, W, H) {
  const lab = new Int32Array(W*H), st = new Int32Array(W*H); let best = 0, bestN = 0, n = 0;
  for (let s = 0; s < W*H; s++) if (a[s] > 127 && !lab[s]) {
    n++; let sp = 0, c = 0; st[sp++] = s; lab[s] = n;
    while (sp) { const p = st[--sp]; c++; const x = p%W;
      for (const q of [x?p-1:-1, x<W-1?p+1:-1, p-W, p+W])
        if (q >= 0 && q < W*H && a[q] > 127 && !lab[q]) { lab[q] = n; st[sp++] = q; } }
    if (c > bestN) { bestN = c; best = n; }
  }
  const o = new Float32Array(W*H);
  if (!best) return {a:o, n:0};
  for (let p = 0; p < W*H; p++) {
    if (lab[p] === best) o[p] = a[p];
    else if (!lab[p]) { const x = p%W; // frange adoucie attachée au morceau gardé
      if ((x && lab[p-1]===best)||(x<W-1&&lab[p+1]===best)||lab[p-W]===best||lab[p+W]===best) o[p] = a[p]; }
  }
  return {a:o, n:bestN};
}

// Marching squares, iso 127.5 : boucles de points
function contours(a, W, H) {
  const iso = 127.5, pts = new Map(), next = new Map();
  const V = (x,y) => (x<0||y<0||x>=W||y>=H) ? 0 : a[y*W+x];
  const key = (x,y,v) => ((y+1)*(W+2)+(x+1))*2+v;
  const P = (x,y,v) => { const k = key(x,y,v); if (!pts.has(k)) {
      const p = V(x,y), q = v ? V(x,y+1) : V(x+1,y), t = (iso-p)/(q-p);
      pts.set(k, v ? [x, y+t] : [x+t, y]); } return k; };
  const add = (p,q) => next.set(p,q);
  for (let y = -1; y < H; y++) for (let x = -1; x < W; x++) {
    const c = (V(x,y)>iso?1:0)|(V(x+1,y)>iso?2:0)|(V(x+1,y+1)>iso?4:0)|(V(x,y+1)>iso?8:0);
    if (!c || c === 15) continue;
    const T = () => P(x,y,0), B = () => P(x,y+1,0), L = () => P(x,y,1), R = () => P(x+1,y,1);
    switch (c) { // matière à droite du sens de parcours
      case 1: add(T(),L()); break; case 2: add(R(),T()); break; case 4: add(B(),R()); break; case 8: add(L(),B()); break;
      case 3: add(R(),L()); break; case 6: add(B(),T()); break; case 12: add(L(),R()); break; case 9: add(T(),B()); break;
      case 14: add(L(),T()); break; case 13: add(T(),R()); break; case 11: add(R(),B()); break; case 7: add(B(),L()); break;
      case 5: add(T(),L()); add(B(),R()); break; case 10: add(R(),T()); add(L(),B()); break;
    }
  }
  const loops = [];
  while (next.size) {
    const s = next.keys().next().value; let k = s; const l = [];
    while (next.has(k)) { l.push(pts.get(k)); const n = next.get(k); next.delete(k); k = n; }
    if (l.length > 7) loops.push(l);
  }
  return loops;
}

function smoothLoop(l, it) {
  for (let i = 0; i < it; i++) l = l.map((p,j) => { const a = l[(j+l.length-1)%l.length], b = l[(j+1)%l.length];
    return [(a[0]+2*p[0]+b[0])/4, (a[1]+2*p[1]+b[1])/4]; });
  return l;
}
function resample(l, h) {
  const d = [0]; for (let i = 0; i < l.length; i++) { const a = l[i], b = l[(i+1)%l.length]; d.push(d[i]+Math.hypot(b[0]-a[0], b[1]-a[1])); }
  const L = d[l.length], n = Math.max(6, Math.round(L/h)), o = []; let j = 0;
  for (let i = 0; i < n; i++) { const t = L*i/n; while (d[j+1] < t) j++;
    const a = l[j], b = l[(j+1)%l.length], u = (t-d[j])/(d[j+1]-d[j]||1); o.push([a[0]+u*(b[0]-a[0]), a[1]+u*(b[1]-a[1])]); }
  return o;
}

function buildMesh(alpha, W, H, target) {
  const k = keepLargest(alpha, W, H);
  if (k.n < 60) return null;
  let loops = contours(k.a, W, H).map(l => smoothLoop(l, 3));
  if (!loops.length) return null;
  let area = 0, per = 0;
  for (const l of loops) for (let i = 0; i < l.length; i++) { const a = l[i], b = l[(i+1)%l.length]; area += (a[0]*b[1]-b[0]*a[1])/2; per += Math.hypot(b[0]-a[0], b[1]-a[1]); }
  area = Math.abs(area);
  // pas h tel que intérieur + bord = target
  const q = 2/Math.sqrt(3)*area, b2 = per*.5, h = (b2+Math.sqrt(b2*b2+4*target*q))/(2*target);
  const bl = loops.map(l => resample(l, h)), xy = []; let nb = 0;
  for (const l of bl) for (const p of l) { xy.push(p[0], p[1]); nb++; }
  const inside = (x,y) => { let c = false;
    for (const l of bl) for (let i = 0, j = l.length-1; i < l.length; j = i++) { const a = l[i], b = l[j];
      if ((a[1]>y) !== (b[1]>y) && x < (b[0]-a[0])*(y-a[1])/(b[1]-a[1])+a[0]) c = !c; } return c; };
  let x0=1e9,y0=1e9,x1=-1e9,y1=-1e9; for (let i = 0; i < nb; i++) { x0=Math.min(x0,xy[2*i]);x1=Math.max(x1,xy[2*i]);y0=Math.min(y0,xy[2*i+1]);y1=Math.max(y1,xy[2*i+1]); }
  let sd = 7; const rnd = () => (sd = (sd*16807)%2147483647)/2147483647-.5;
  const hy = h*Math.sqrt(3)/2; let row = 0;
  for (let y = y0+hy*.6; y < y1; y += hy, row++) for (let x = x0+(row&1?h*.5:0)+h*.3; x < x1; x += h) {
    const px = x+rnd()*h*.12, py = y+rnd()*h*.12; if (!inside(px,py)) continue;
    let ok = true; for (let i = 0; i < nb && ok; i++) { const dx = xy[2*i]-px, dy = xy[2*i+1]-py; if (dx*dx+dy*dy < h*h*.42) ok = false; }
    if (ok) xy.push(px, py);
  }
  const tri = new Delaunator(Float64Array.from(xy)).triangles, T = [];
  for (let i = 0; i < tri.length; i += 3) { const a = tri[i], b = tri[i+1], c = tri[i+2];
    const ar = ((xy[2*b]-xy[2*a])*(xy[2*c+1]-xy[2*a+1])-(xy[2*c]-xy[2*a])*(xy[2*b+1]-xy[2*a+1]))/2;
    if (Math.abs(ar) < h*h*.015) continue;
    if (!inside((xy[2*a]+xy[2*b]+xy[2*c])/3, (xy[2*a+1]+xy[2*b+1]+xy[2*c+1])/3)) continue;
    ar > 0 ? T.push(a,b,c) : T.push(a,c,b); }
  if (T.length < 12) return null;
  // plus grand ensemble de triangles reliés par une arête
  const nt = T.length/3, em = new Map(), par = Int32Array.from({length:nt}, (_,i) => i);
  const f = i => { while (par[i] !== i) i = par[i] = par[par[i]]; return i; };
  for (let t = 0; t < nt; t++) for (let e = 0; e < 3; e++) { const a = T[3*t+e], b = T[3*t+(e+1)%3], kk = Math.min(a,b)*1e5+Math.max(a,b);
    if (em.has(kk)) par[f(t)] = f(em.get(kk)); else em.set(kk, t); }
  const cnt = new Int32Array(nt); for (let t = 0; t < nt; t++) cnt[f(t)]++;
  const bi = cnt.indexOf(Math.max(...cnt)), map = new Int32Array(xy.length/2).fill(-1), X = [], Y = [], TT = [];
  for (let t = 0; t < nt; t++) if (f(t) === bi) for (let e = 0; e < 3; e++) { const p = T[3*t+e]; if (map[p] < 0) { map[p] = X.length; X.push(xy[2*p]); Y.push(xy[2*p+1]); } TT.push(map[p]); }
  return {X:Float64Array.from(X), Y:Float64Array.from(Y), T:Int32Array.from(TT), size:Math.max(x1-x0, y1-y0), loops:bl};
}

/* ---------- éléments finis ---------- */

// Raideur d'un triangle DKT. ddl : w, w,x, w,y par sommet. D : matrice 3x3
function dkt(x, y, D, K) {
  const A2 = (x[1]-x[0])*(y[2]-y[0])-(x[2]-x[0])*(y[1]-y[0]);
  const bx = [(y[1]-y[2])/A2,(y[2]-y[0])/A2,(y[0]-y[1])/A2], by = [(x[2]-x[1])/A2,(x[0]-x[2])/A2,(x[1]-x[0])/A2];
  const gx = [], gy = []; // gradient (6 noeuds) en fonction des 9 ddl
  for (let i = 0; i < 3; i++) { const a = new Float64Array(9), b = new Float64Array(9); a[3*i+1] = 1; b[3*i+2] = 1; gx.push(a); gy.push(b); }
  for (let e = 0; e < 3; e++) { const i = e, j = (e+1)%3, dx = x[j]-x[i], dy = y[j]-y[i], L = Math.hypot(dx,dy), s = dx/L, c = dy/L;
    const gs = new Float64Array(9), gn = new Float64Array(9); // tangente (s,c), normale (c,-s)
    gs[3*j] = 1.5/L; gs[3*i] = -1.5/L;
    for (const n of [i,j]) { gs[3*n+1] = -.25*s; gs[3*n+2] = -.25*c; gn[3*n+1] = .5*c; gn[3*n+2] = -.5*s; }
    const a = new Float64Array(9), b = new Float64Array(9);
    for (let k = 0; k < 9; k++) { a[k] = s*gs[k]+c*gn[k]; b[k] = c*gs[k]-s*gn[k]; }
    gx.push(a); gy.push(b); }
  K.fill(0); const w = A2/6;
  for (const l of [[.5,.5,0],[0,.5,.5],[.5,0,.5]]) {
    const dN = [[],[]];
    for (let i = 0; i < 3; i++) { dN[0][i] = (4*l[i]-1)*bx[i]; dN[1][i] = (4*l[i]-1)*by[i]; }
    for (let e = 0; e < 3; e++) { const i = e, j = (e+1)%3; dN[0][3+e] = 4*(l[i]*bx[j]+l[j]*bx[i]); dN[1][3+e] = 4*(l[i]*by[j]+l[j]*by[i]); }
    const k1 = new Float64Array(9), k2 = new Float64Array(9), k3 = new Float64Array(9);
    for (let n = 0; n < 6; n++) for (let k = 0; k < 9; k++) { k1[k] += dN[0][n]*gx[n][k]; k2[k] += dN[1][n]*gy[n][k]; k3[k] += dN[1][n]*gx[n][k]+dN[0][n]*gy[n][k]; }
    for (let i = 0; i < 9; i++) { const a = D[0]*k1[i]+D[1]*k2[i]+D[2]*k3[i], b = D[3]*k1[i]+D[4]*k2[i]+D[5]*k3[i], c = D[6]*k1[i]+D[7]*k2[i]+D[8]*k3[i];
      for (let j = 0; j < 9; j++) K[i*9+j] += w*(a*k1[j]+b*k2[j]+c*k3[j]); }
  }
}

function rcm(n, T) {
  const adj = Array.from({length:n}, () => new Set());
  for (let i = 0; i < T.length; i += 3) for (let e = 0; e < 3; e++) { const a = T[i+e], b = T[i+(e+1)%3]; adj[a].add(b); adj[b].add(a); }
  const bfs = s => { const o = [s], v = new Uint8Array(n); v[s] = 1; for (let i = 0; i < o.length; i++) for (const b of [...adj[o[i]]].sort((p,q) => adj[p].size-adj[q].size)) if (!v[b]) { v[b] = 1; o.push(b); } return o; };
  let s = 0; for (let i = 0; i < 3; i++) { const o = bfs(s); s = o[o.length-1]; }
  const o = bfs(s).reverse(), p = new Int32Array(n).fill(-1); o.forEach((v,i) => p[v] = i); return p;
}

// Matrice tridiagonale symétrique : valeurs et vecteurs propres (QL implicite)
function tql2(d, e, n, Z) {
  for (let i = 1; i < n; i++) e[i-1] = e[i]; e[n-1] = 0;
  for (let l = 0; l < n; l++) { let it = 0, m;
    do { for (m = l; m < n-1; m++) { const dd = Math.abs(d[m])+Math.abs(d[m+1]); if (Math.abs(e[m]) <= 1e-16*dd) break; }
      if (m !== l) { if (it++ > 80) break;
        let g = (d[l+1]-d[l])/(2*e[l]), r = Math.hypot(g,1); g = d[m]-d[l]+e[l]/(g+(g>=0?r:-r));
        let s = 1, c = 1, p = 0, i;
        for (i = m-1; i >= l; i--) { let f = s*e[i]; const b = c*e[i]; r = Math.hypot(f,g); e[i+1] = r; if (r === 0) { d[i+1] -= p; e[m] = 0; break; }
          s = f/r; c = g/r; g = d[i+1]-p; r = (d[i]-g)*s+2*c*b; p = s*r; d[i+1] = g+p; g = c*r-b;
          const a = i*n, q = (i+1)*n; for (let k = 0; k < n; k++) { f = Z[q+k]; Z[q+k] = s*Z[a+k]+c*f; Z[a+k] = c*Z[a+k]-s*f; } }
        if (r === 0 && i >= l) continue; d[l] -= p; e[l] = g; e[m] = 0; }
    } while (m !== l); }
}

/* Modes élastiques de la plaque, longueur ramenée à 1, raideur et masse surfacique à 1.
   Renvoie lam (omega²) et phi (nModes × nNoeuds), normés en masse. */
function solveModes(mesh, mat, want) {
  const n = mesh.X.length, p = rcm(n, mesh.T), N = 3*n, S = 1/mesh.size;
  const nu21 = mat.nu*mat.E2/mat.E1, den = 1-mat.nu*nu21, G = mat.G || mat.E1/(2*(1+mat.nu));
  const D = [1, nu21, 0, nu21, mat.E2/mat.E1, 0, 0, 0, G*den/mat.E1];
  const first = new Int32Array(N).fill(1e9), M = new Float64Array(N), T = mesh.T;
  for (let t = 0; t < T.length; t += 3) { const m = Math.min(p[T[t]],p[T[t+1]],p[T[t+2]])*3;
    for (let e = 0; e < 3; e++) for (let k = 0; k < 3; k++) { const i = p[T[t+e]]*3+k; if (m < first[i]) first[i] = m; } }
  const ptr = new Int32Array(N+1); for (let i = 0; i < N; i++) ptr[i+1] = ptr[i]+i-first[i]+1;
  const A = new Float64Array(ptr[N]), Ke = new Float64Array(81); // A[ptr[i]+j-first[i]]
  for (let t = 0; t < T.length; t += 3) { const v = [T[t],T[t+1],T[t+2]], x = v.map(i => mesh.X[i]*S), y = v.map(i => mesh.Y[i]*S);
    dkt(x, y, D, Ke); const ar = ((x[1]-x[0])*(y[2]-y[0])-(x[2]-x[0])*(y[1]-y[0]))/2;
    for (let a = 0; a < 9; a++) { const i = p[v[a/3|0]]*3+a%3; if (a%3 === 0) M[i] += ar/3;
      for (let b = 0; b < 9; b++) { const j = p[v[b/3|0]]*3+b%3; if (j <= i) A[ptr[i]+j-first[i]] += Ke[a*9+b]; } } }
  const v0 = [0,1,2].map(k => { const v = new Float64Array(N); for (let i = 0; i < n; i++) v[3*p[i]] = k===0?1:k===1?mesh.X[i]*S:mesh.Y[i]*S; return v; });
  const {lam, vec, act} = eig(N, first, ptr, A, M, v0, want, 2), phi = new Float32Array(lam.length*n);
  for (let i = 0; i < lam.length; i++) for (let k = 0; k < n; k++) phi[i*n+k] = vec[i][p[k]];
  let area = 0; const mn = new Float64Array(n); for (let k = 0; k < n; k++) area += mn[k] = M[3*p[k]];
  return {n, lam:Float64Array.from(lam), phi, m:mn, area, nm:lam.length};
}

/* Plus petits modes de K v = lam M v, K en profil (écrasée), M diagonale (zéros permis),
   rig : mouvements rigides à écarter. vec est limité aux ddl qui portent une masse (act). */
function eig(N, first, ptr, A, M, rig, want, sigma) {
  for (let i = 0; i < N; i++) A[ptr[i+1]-1] += sigma*M[i];
  for (let i = 0; i < N; i++) { const fi = first[i], oi = ptr[i]-fi; // Cholesky en profil
    for (let j = fi; j < i; j++) { const fj = first[j], oj = ptr[j]-fj; let s = A[oi+j]; for (let k = fi > fj ? fi : fj; k < j; k++) s -= A[oi+k]*A[oj+k]; A[oi+j] = s/A[oj+j]; }
    let s = A[oi+i]; for (let k = fi; k < i; k++) s -= A[oi+k]*A[oi+k]; A[oi+i] = Math.sqrt(Math.max(s,1e-30)); }
  const solve = b => { for (let i = 0; i < N; i++) { const o = ptr[i]-first[i]; let s = b[i]; for (let k = first[i]; k < i; k++) s -= A[o+k]*b[k]; b[i] = s/A[o+i]; }
    for (let i = N-1; i >= 0; i--) { const o = ptr[i]-first[i], v = b[i] /= A[o+i]; for (let k = first[i]; k < i; k++) b[k] -= A[o+k]*v; } };
  const act = []; for (let i = 0; i < N; i++) if (M[i] > 0) act.push(i);
  const n = act.length, m = Float64Array.from(act, i => M[i]), steps = Math.min(n-rig.length, Math.round(want*2.1)+30), Q = [], al = new Float64Array(steps), be = new Float64Array(steps+1);
  const dot = (a,b) => { let s = 0; for (let i = 0; i < n; i++) s += m[i]*a[i]*b[i]; return s; };
  const basis = []; const ortho = v => { for (let r = 0; r < 2; r++) for (const u of [basis,Q]) for (const b of u) { const c = dot(v,b); for (let k = 0; k < n; k++) v[k] -= c*b[k]; } };
  const unit = v => { const l = Math.sqrt(dot(v,v)); for (let k = 0; k < n; k++) v[k] /= l; return v; };
  for (const r of rig) { const v = Float64Array.from(act, i => r[i]); ortho(v); basis.push(unit(v)); }
  let sd = 12345, q = new Float64Array(n); for (let i = 0; i < n; i++) q[i] = (sd = (sd*16807)%2147483647)/2147483647-.5;
  ortho(q); unit(q);
  const rhs = new Float64Array(N); let st = 0;
  for (; st < steps; st++) { Q.push(q); rhs.fill(0); for (let k = 0; k < n; k++) rhs[act[k]] = m[k]*q[k]; solve(rhs);
    const w = new Float64Array(n); for (let k = 0; k < n; k++) w[k] = rhs[act[k]]; al[st] = dot(w,q); const w0 = Math.sqrt(dot(w,w)); ortho(w);
    const l = Math.sqrt(dot(w,w)); if (l < 1e-13*w0) { st++; break; } be[st+1] = l; for (let k = 0; k < n; k++) w[k] /= l; q = w; }
  const d = al.slice(0,st), e = be.slice(0,st), Z = new Float64Array(st*st); for (let i = 0; i < st; i++) Z[i*st+i] = 1;
  tql2(d, e, st, Z);
  const ord = Array.from(d.keys()).sort((a,b) => d[b]-d[a]).slice(0, Math.min(want, st*.5|0));
  const vec = ord.map(c => { const v = new Float64Array(n); for (let s = 0; s < st; s++) { const z = Z[c*st+s], u = Q[s]; for (let k = 0; k < n; k++) v[k] += z*u[k]; } return v; });
  return {lam:ord.map(c => 1/d[c]-sigma), vec, act};
}

/* ---------- volumes : coques (facettes DKT + membrane à rotation) et solides (tétraèdres à 10 nœuds) ----------
   Longueur ramenée à 1, module E1 à 1, masse volumique à 1 : omega = sqrt(lam*E1/rho)/L. */

function bound(mesh) { const c = new Map(), T = mesh.T; for (let t = 0; t < T.length; t += 3) for (let e = 0; e < 3; e++) { const a = T[t+e], b = T[t+(e+1)%3], k = Math.min(a,b)*1e5+Math.max(a,b); c.set(k,(c.get(k)||0)+1); }
  const o = new Uint8Array(mesh.X.length); for (const [k,v] of c) if (v === 1) { o[Math.floor(k/1e5)] = 1; o[k%1e5] = 1; } return o; }

// Gonflement : -lap(psi) = 1, psi = 0 au bord ; renvoie psi/max
function inflate(mesh) {
  const n = mesh.X.length, bd = bound(mesh), T = mesh.T, X = mesh.X, Y = mesh.Y, E = [], b = new Float64Array(n), dg = new Float64Array(n);
  for (let t = 0; t < T.length; t += 3) { const v = [T[t],T[t+1],T[t+2]], A2 = (X[v[1]]-X[v[0]])*(Y[v[2]]-Y[v[0]])-(X[v[2]]-X[v[0]])*(Y[v[1]]-Y[v[0]]);
    for (let i = 0; i < 3; i++) { b[v[i]] += A2/6; const i1 = v[(i+1)%3], i2 = v[(i+2)%3]; for (let j = 0; j < 3; j++) { const j1 = v[(j+1)%3], j2 = v[(j+2)%3], k = ((Y[i1]-Y[i2])*(Y[j1]-Y[j2])+(X[i2]-X[i1])*(X[j2]-X[j1]))/(2*A2); E.push(v[i],v[j],k); if (i === j) dg[v[i]] += k; } } }
  const mul = x => { const y = new Float64Array(n); for (let e = 0; e < E.length; e += 3) if (!bd[E[e]] && !bd[E[e+1]]) y[E[e]] += E[e+2]*x[E[e+1]]; return y; };
  const x = new Float64Array(n), r = b.map((v,i) => bd[i] ? 0 : v), z = r.map((v,i) => v/dg[i]); let p = z.slice(), rz = r.reduce((s,v,i) => s+v*z[i], 0); const r0 = rz;
  for (let it = 0; it < 400 && rz > 1e-14*r0; it++) { const q = mul(p), a = rz/p.reduce((s,v,i) => s+v*q[i], 0); for (let i = 0; i < n; i++) { x[i] += a*p[i]; r[i] -= a*q[i]; z[i] = r[i]/dg[i]; } const w = r.reduce((s,v,i) => s+v*z[i], 0), k = w/rz; rz = w; for (let i = 0; i < n; i++) p[i] = z[i]+k*p[i]; }
  const mx = Math.max(...x)||1; return x.map(v => Math.max(0,v/mx));
}

// Surface bombée à partir du contour. Coordonnées centrées, longueur 1.
function domeSurface(mesh, relief) {
  const n = mesh.X.length, S = 1/mesh.size, psi = inflate(mesh), P = new Float64Array(3*n); let cx = 0, cy = 0; for (let i = 0; i < n; i++) { cx += mesh.X[i]/n; cy += mesh.Y[i]/n; }
  for (let i = 0; i < n; i++) { P[3*i] = (mesh.X[i]-cx)*S; P[3*i+1] = (mesh.Y[i]-cy)*S; P[3*i+2] = relief*(psi[i]**.7-.4); }
  return {P, T:mesh.T, fib:[1,0,0]};
}

// Objet tourné : la silhouette donne le rayon à chaque hauteur ; open = part coupée en bas
function turnedSurface(alpha, W, H, open, target) {
  const k = keepLargest(alpha, W, H); if (k.n < 60) return null;
  let pr = []; for (let y = 0; y < H; y++) { let a = -1, b = -1; for (let x = 0; x < W; x++) if (k.a[y*W+x] > 127) { if (a < 0) a = x; b = x; } if (a >= 0) pr.push([(b-a+1)/2, y]); }
  const h0 = pr.length; if (h0 < 12) return null;
  for (let r = 0; r < 4; r++) pr = pr.map((p,i) => [(pr[Math.max(0,i-1)][0]+2*p[0]+pr[Math.min(pr.length-1,i+1)][0])/4, p[1]]);
  if (open > .01) pr = pr.slice(0, Math.max(8, Math.round(h0*(1-open)))); else pr.push([0, pr[pr.length-1][1]+.5]);
  pr.unshift([0, pr[0][1]-.5]); // calotte du haut, toujours fermée
  let ar = 0, len = 0; for (let i = 1; i < pr.length; i++) { const d = Math.hypot(pr[i][0]-pr[i-1][0], pr[i][1]-pr[i-1][1]); len += d; ar += Math.PI*(pr[i][0]+pr[i-1][0])*d; }
  const h = Math.sqrt(ar*2/Math.sqrt(3)/target), m = Math.max(4, Math.round(len/(h*.87))), V = [], T = [], rings = []; let j = 0, s = 0;
  for (let i = 0; i <= m; i++) { const t = len*i/m; let d; while ((d = Math.hypot(pr[j+1][0]-pr[j][0], pr[j+1][1]-pr[j][1])), s+d < t-1e-9 && j < pr.length-2) { s += d; j++; }
    const u = Math.min(1, (t-s)/d), r = pr[j][0]+u*(pr[j+1][0]-pr[j][0]), y = pr[j][1]+u*(pr[j+1][1]-pr[j][1]), c = r < h*.3 ? 1 : Math.max(5, Math.round(2*Math.PI*r/h)), ring = [];
    for (let q = 0; q < c; q++) { const a = 2*Math.PI*(q+(i&1)*.5)/c; ring.push(V.length/3); V.push(c === 1 ? 0 : r*Math.cos(a), y, c === 1 ? 0 : r*Math.sin(a)); } rings.push({ring, o:(i&1)*.5}); }
  for (let i = 0; i < m; i++) { const A = rings[i], B = rings[i+1], a = A.ring, b = B.ring; if (a.length === 1 && b.length === 1) continue;
    if (a.length === 1) { for (let q = 0; q < b.length; q++) T.push(a[0], b[q], b[(q+1)%b.length]); continue; } if (b.length === 1) { for (let q = 0; q < a.length; q++) T.push(b[0], a[(q+1)%a.length], a[q]); continue; }
    let p = 0, q = 0; const fa = x => (x+A.o)/a.length, fb = x => (x+B.o)/b.length;
    while (p < a.length || q < b.length) { if (q >= b.length || (p < a.length && fa(p+1) < fb(q+1))) { T.push(a[p%a.length], b[q%b.length], a[(p+1)%a.length]); p++; } else { T.push(a[p%a.length], b[q%b.length], b[(q+1)%b.length]); q++; } } }
  return center(V, T, [0,1,0]);
}
function center(V, T, fib) { const lo = [1e9,1e9,1e9], hi = [-1e9,-1e9,-1e9]; for (let i = 0; i < V.length; i++) { lo[i%3] = Math.min(lo[i%3],V[i]); hi[i%3] = Math.max(hi[i%3],V[i]); }
  const L = Math.max(hi[0]-lo[0],hi[1]-lo[1],hi[2]-lo[2]), map = new Map(), P = [], TT = []; for (const t of T) { if (!map.has(t)) { map.set(t, P.length/3); for (let k = 0; k < 3; k++) P.push((V[3*t+k]-(lo[k]+hi[k])/2)/L); } TT.push(map.get(t)); }
  return {P:Float64Array.from(P), T:Int32Array.from(TT), fib}; }

// Membrane à rotation dans le plan (Allman) : ddl u, v, rz par sommet
function allman(x, y, C, K) {
  const A2 = (x[1]-x[0])*(y[2]-y[0])-(x[2]-x[0])*(y[1]-y[0]);
  const bx = [(y[1]-y[2])/A2,(y[2]-y[0])/A2,(y[0]-y[1])/A2], by = [(x[2]-x[1])/A2,(x[0]-x[2])/A2,(x[1]-x[0])/A2], U = [], V = [];
  for (let i = 0; i < 3; i++) { const a = new Float64Array(9), b = new Float64Array(9); a[3*i] = 1; b[3*i+1] = 1; U.push(a); V.push(b); }
  for (let i = 0; i < 3; i++) { const j = (i+1)%3, dx = x[j]-x[i], dy = y[j]-y[i], a = new Float64Array(9), b = new Float64Array(9); a[3*i] = a[3*j] = .5; b[3*i+1] = b[3*j+1] = .5; a[3*i+2] = -dy/8; a[3*j+2] = dy/8; b[3*i+2] = dx/8; b[3*j+2] = -dx/8; U.push(a); V.push(b); }
  K.fill(0); const w = A2/6;
  for (const l of [[.5,.5,0],[0,.5,.5],[.5,0,.5]]) { const dx = [], dy = []; for (let i = 0; i < 3; i++) { dx[i] = (4*l[i]-1)*bx[i]; dy[i] = (4*l[i]-1)*by[i]; } for (let i = 0; i < 3; i++) { const j = (i+1)%3; dx[3+i] = 4*(l[i]*bx[j]+l[j]*bx[i]); dy[3+i] = 4*(l[i]*by[j]+l[j]*by[i]); }
    const e = [new Float64Array(9),new Float64Array(9),new Float64Array(9)]; for (let n = 0; n < 6; n++) for (let k = 0; k < 9; k++) { e[0][k] += dx[n]*U[n][k]; e[1][k] += dy[n]*V[n][k]; e[2][k] += dy[n]*U[n][k]+dx[n]*V[n][k]; }
    for (let i = 0; i < 9; i++) for (let r = 0; r < 3; r++) { const s = w*(C[r*3]*e[0][i]+C[r*3+1]*e[1][i]+C[r*3+2]*e[2][i]); for (let j = 0; j < 9; j++) K[i*9+j] += s*e[r][j]; } }
  const g = new Float64Array(9); for (let i = 0; i < 3; i++) { g[3*i] = by[i]/2; g[3*i+1] = -bx[i]/2; g[3*i+2] = 1/3; } // rotation moyenne liée à celle du triangle
  const q = .02*C[8]*A2/2; for (let i = 0; i < 9; i++) for (let j = 0; j < 9; j++) K[i*9+j] += q*g[i]*g[j];
}

const cross = (a,b) => [a[1]*b[2]-a[2]*b[1], a[2]*b[0]-a[0]*b[2], a[0]*b[1]-a[1]*b[0]], dot3 = (a,b) => a[0]*b[0]+a[1]*b[1]+a[2]*b[2], nrm = a => { const l = Math.hypot(a[0],a[1],a[2])||1; return [a[0]/l,a[1]/l,a[2]/l]; };
function profile(nd, dof, els) { // els : listes de nœuds déjà renumérotés
  const N = nd*dof, first = new Int32Array(N); for (let i = 0; i < N; i++) first[i] = i; for (const e of els) { let m = 1e9; for (const a of e) if (a < m) m = a; m *= dof; for (const a of e) for (let k = 0; k < dof; k++) if (m < first[a*dof+k]) first[a*dof+k] = m; }
  const ptr = new Int32Array(N+1); for (let i = 0; i < N; i++) ptr[i+1] = ptr[i]+i-first[i]+1; return {N, first, ptr, A:new Float64Array(ptr[N])}; }
function rigid(n, dof, p, P) { return [0,1,2,3,4,5].map(k => { const v = new Float64Array(n*dof); for (let i = 0; i < n; i++) { const o = p[i]*dof, r = [P[3*i],P[3*i+1],P[3*i+2]]; if (k < 3) v[o+k] = 1; else { const a = [0,0,0]; a[k-3] = 1; const c = cross(a,r); for (let j = 0; j < 3; j++) v[o+j] = c[j]; } } return v; }); }
function surfData(P, T) { const n = P.length/3, N = new Float64Array(3*n), aw = new Float64Array(n); for (let t = 0; t < T.length; t += 3) { const g = i => [P[3*T[t+i]],P[3*T[t+i]+1],P[3*T[t+i]+2]], a = g(0), b = g(1), c = g(2), x = cross([b[0]-a[0],b[1]-a[1],b[2]-a[2]],[c[0]-a[0],c[1]-a[1],c[2]-a[2]]), A = Math.hypot(...x)/2; for (let e = 0; e < 3; e++) { aw[T[t+e]] += A/3; for (let k = 0; k < 3; k++) N[3*T[t+e]+k] += x[k]; } }
  for (let i = 0; i < n; i++) { const u = nrm([N[3*i],N[3*i+1],N[3*i+2]]); N[3*i] = u[0]; N[3*i+1] = u[1]; N[3*i+2] = u[2]; } return {N, aw}; }

function solveShell(sf, mat, t, want) {
  const {P, T, fib} = sf, n = P.length/3, p = rcm(n, T), els = []; for (let e = 0; e < T.length; e += 3) els.push([p[T[e]],p[T[e+1]],p[T[e+2]]]);
  const {N, first, ptr, A} = profile(n, 6, els), M = new Float64Array(N), nu21 = mat.nu*mat.E2/mat.E1, den = 1-mat.nu*nu21, G = mat.G || mat.E1/(2*(1+mat.nu)), C0 = [1/den,nu21/den,0,nu21/den,mat.E2/mat.E1/den,0,0,0,G/mat.E1], Kb = new Float64Array(81), Km = new Float64Array(81);
  els.forEach((el,ei) => { const g = i => { const a = T[3*ei+i]; return [P[3*a],P[3*a+1],P[3*a+2]]; }, a = g(0), b = g(1), c = g(2), ab = [b[0]-a[0],b[1]-a[1],b[2]-a[2]], ac = [c[0]-a[0],c[1]-a[1],c[2]-a[2]], e1 = nrm(ab), cr = cross(ab,ac), ar = Math.hypot(...cr)/2, e3 = nrm(cr), e2 = cross(e3,e1);
    const x = [0,dot3(ab,e1),dot3(ac,e1)], y = [0,0,dot3(ac,e2)], fx = dot3(fib,e1), fy = dot3(fib,e2), fl = Math.hypot(fx,fy); let cs = 1, sn = 0; if (fl > 1e-6) { cs = fx/fl; sn = fy/fl; }
    const R = [cs*cs,sn*sn,cs*sn, sn*sn,cs*cs,-cs*sn, -2*cs*sn,2*cs*sn,cs*cs-sn*sn], C = new Array(9).fill(0); for (let i = 0; i < 3; i++) for (let j = 0; j < 3; j++) for (let k = 0; k < 3; k++) for (let l = 0; l < 3; l++) C[i*3+j] += R[k*3+i]*C0[k*3+l]*R[l*3+j];
    dkt(x, y, C, Kb); allman(x, y, C, Km); const kb = t*t*t/12, km = t;
    // ddl locaux en fonction des globaux : flexion (w, w,x = -ry', w,y = rx'), membrane (u, v, rz')
    const Z = [0,0,0], tb = [[e3,Z],[Z,[-e2[0],-e2[1],-e2[2]]],[Z,e1]], tm = [[e1,Z],[e2,Z],[Z,e3]], row = (tt,i) => tt[i%3];
    for (let k = 0; k < 3; k++) for (let d = 0; d < 3; d++) M[el[k]*6+d] += ar*t/3;
    for (let I = 0; I < 3; I++) for (let J = 0; J < 3; J++) for (let di = 0; di < 6; di++) { const gi = el[I]*6+di; for (let dj = 0; dj < 6; dj++) { const gj = el[J]*6+dj; if (gj > gi) continue; let s = 0;
      for (let q = 0; q < 3; q++) { const bi = row(tb,q)[di/3|0][di%3], mi = row(tm,q)[di/3|0][di%3]; if (bi) for (let r = 0; r < 3; r++) s += kb*bi*Kb[(3*I+q)*9+3*J+r]*tb[r][dj/3|0][dj%3]; if (mi) for (let r = 0; r < 3; r++) s += km*mi*Km[(3*I+q)*9+3*J+r]*tm[r][dj/3|0][dj%3]; }
      A[ptr[gi]+gj-first[gi]] += s; } } });
  const r = eig(N, first, ptr, A, M, rigid(n,6,p,P), want, t*t/6), phi = new Float32Array(r.lam.length*n*3);
  r.vec.forEach((v,i) => { for (let k = 0; k < n; k++) for (let d = 0; d < 3; d++) phi[(i*n+k)*3+d] = v[3*p[k]+d]; });
  return {n, lam:r.lam, nm:r.lam.length, phi, P, T, ...surfData(P,T), shell:true};
}

// Bloc plein, bords arrondis : deux peaux de triangles, prismes coupés en tétraèdres quadratiques
function solveSolid(mesh, mat, relief, want) {
  const nv = mesh.X.length, S = 1/mesh.size, psi = inflate(mesh), bd = bound(mesh), edge = bd.reduce((s,v) => s+v, 0) > .62*nv ? 1 : .35, ly = relief > .4 ? 2 : 1, V = [], T = mesh.T; let cx = 0, cy = 0; for (let i = 0; i < nv; i++) { cx += mesh.X[i]/nv; cy += mesh.Y[i]/nv; }
  for (let l = 0; l <= ly; l++) for (let i = 0; i < nv; i++) V.push([(mesh.X[i]-cx)*S, (mesh.Y[i]-cy)*S, relief*(edge+(1-edge)*Math.sqrt(psi[i]))*(l/ly-.5)]);
  const mid = new Map(), md = (a,b) => { const k = Math.min(a,b)*1e6+Math.max(a,b); if (!mid.has(k)) { mid.set(k, V.length); V.push([0,1,2].map(i => (V[a][i]+V[b][i])/2)); } return mid.get(k); };
  const tets = [], vol6 = (a,b,c,d) => { const s = (u,v) => [V[u][0]-V[v][0],V[u][1]-V[v][1],V[u][2]-V[v][2]]; return dot3(cross(s(b,a),s(c,a)),s(d,a)); };
  for (let l = 0; l < ly; l++) for (let t = 0; t < T.length; t += 3) { const s = [T[t],T[t+1],T[t+2]].sort((a,b) => a-b), a = s.map(i => i+l*nv), b = s.map(i => i+(l+1)*nv); for (const q of [[a[0],a[1],a[2],b[2]],[a[0],a[1],b[1],b[2]],[a[0],b[0],b[1],b[2]]]) { if (vol6(...q) < 0) [q[0],q[1]] = [q[1],q[0]]; tets.push(q); } }
  const E = [[0,1],[1,2],[2,0],[0,3],[1,3],[2,3]], el0 = tets.map(q => [...q, ...E.map(([i,j]) => md(q[i],q[j]))]), n = V.length;
  const adj = Array.from({length:n}, () => new Set()); for (const e of el0) for (const a of e) for (const b of e) if (a !== b) adj[a].add(b);
  const bfs = s => { const o = [s], v = new Uint8Array(n); v[s] = 1; for (let i = 0; i < o.length; i++) for (const b of [...adj[o[i]]].sort((c,d) => adj[c].size-adj[d].size)) if (!v[b]) { v[b] = 1; o.push(b); } return o; }; let s0 = 0; for (let i = 0; i < 3; i++) { const o = bfs(s0); s0 = o[o.length-1]; } const p = new Int32Array(n); bfs(s0).reverse().forEach((v,i) => p[v] = i);
  const els = el0.map(e => e.map(a => p[a])), {N, first, ptr, A} = profile(n, 3, els), M = new Float64Array(N);
  const e2 = mat.E2/mat.E1, nu = mat.nu, n23 = mat.G ? .4 : nu, G = (mat.G || mat.E1/(2*(1+nu)))/mat.E1, G23 = e2/(2*(1+n23)), a = 1, b = -nu, c = 1/e2, d = -n23/e2, det = a*(c*c-d*d)-2*b*b*(c-d);
  const C = [[(c*c-d*d)/det, -b*(c-d)/det, -b*(c-d)/det],[0,(a*c-b*b)/det,(b*b-a*d)/det],[0,0,(a*c-b*b)/det]]; C[1][0] = C[0][1]; C[2][0] = C[0][2]; C[2][1] = C[1][2];
  const ga = .58541020, gb = .13819660, Ke = new Float64Array(900);
  tets.forEach((q,ti) => { const X = q.map(i => V[i]), six = vol6(...q), L = []; for (let i = 0; i < 4; i++) { const o = [0,1,2,3].filter(k => k !== i), u = [X[o[1]],X[o[2]]].map(v => [v[0]-X[o[0]][0],v[1]-X[o[0]][1],v[2]-X[o[0]][2]]), g = cross(u[0],u[1]), w = [X[i][0]-X[o[0]][0],X[i][1]-X[o[0]][1],X[i][2]-X[o[0]][2]], s = dot3(g,w); L.push(g.map(v => v/s)); }
    Ke.fill(0); for (let gp = 0; gp < 4; gp++) { const l = [0,1,2,3].map(i => i === gp ? ga : gb), D = []; for (let i = 0; i < 4; i++) D.push(L[i].map(v => v*(4*l[i]-1))); for (const [i,j] of E) D.push([0,1,2].map(k => 4*(l[i]*L[j][k]+l[j]*L[i][k]))); const w = six/24;
      for (let I = 0; I < 10; I++) for (let J = 0; J < 10; J++) { const u = D[I], v = D[J], o = (3*I)*30+3*J;
        Ke[o] += w*(C[0][0]*u[0]*v[0]+G*(u[1]*v[1]+u[2]*v[2])); Ke[o+1] += w*(C[0][1]*u[0]*v[1]+G*u[1]*v[0]); Ke[o+2] += w*(C[0][2]*u[0]*v[2]+G*u[2]*v[0]);
        Ke[o+30] += w*(C[1][0]*u[1]*v[0]+G*u[0]*v[1]); Ke[o+31] += w*(C[1][1]*u[1]*v[1]+G*u[0]*v[0]+G23*u[2]*v[2]); Ke[o+32] += w*(C[1][2]*u[1]*v[2]+G23*u[2]*v[1]);
        Ke[o+60] += w*(C[2][0]*u[2]*v[0]+G*u[0]*v[2]); Ke[o+61] += w*(C[2][1]*u[2]*v[1]+G23*u[1]*v[2]); Ke[o+62] += w*(C[2][2]*u[2]*v[2]+G*u[0]*v[0]+G23*u[1]*v[1]); } }
    const el = els[ti]; for (let I = 0; I < 10; I++) { const ms = six/6*(I < 4 ? 1/36 : 4/27); for (let k = 0; k < 3; k++) { const gi = el[I]*3+k; M[gi] += ms; for (let J = 0; J < 10; J++) for (let m = 0; m < 3; m++) { const gj = el[J]*3+m; if (gj <= gi) A[ptr[gi]+gj-first[gi]] += Ke[(3*I+k)*30+3*J+m]; } } } });
  const r = eig(N, first, ptr, A, M, rigid(n,3,p,V.flat()), want, relief*relief/6);
  // peau : faces vues une seule fois, coupées en quatre
  const F = new Map(); for (const q of tets) for (const [i,j,k] of [[0,2,1],[0,1,3],[1,2,3],[2,0,3]]) { const f = [q[i],q[j],q[k]], key = f.slice().sort((a,b) => a-b).join(); F.has(key) ? F.set(key,null) : F.set(key,f); }
  const map = new Map(), P = [], TT = [], id = i => { if (!map.has(i)) { map.set(i, P.length/3); P.push(...V[i]); } return map.get(i); };
  for (const f of F.values()) if (f) { const [a,b,c] = f, x = md(a,b), y = md(b,c), z = md(c,a); for (const i of [a,x,z,x,b,y,z,y,c,x,y,z]) TT.push(id(i)); }
  const ns = P.length/3, phi = new Float32Array(r.lam.length*ns*3); r.vec.forEach((v,i) => { for (const [g,k] of map) for (let d = 0; d < 3; d++) phi[(i*ns+k)*3+d] = v[3*p[g]+d]; });
  const Pf = Float64Array.from(P), Tf = Int32Array.from(TT); return {n:ns, lam:r.lam, nm:r.lam.length, phi, P:Pf, T:Tf, ...surfData(Pf,Tf), shell:false};
}

function buildVolume(alpha, W, H, mat, vol, relief, t) {
  if (vol === 'tourne') { const s = turnedSurface(alpha, W, H, relief, 820); return s && solveShell(s, mat, t, 110); }
  const mesh = buildMesh(alpha, W, H, vol === 'plein' ? 125 : 820); if (!mesh) return null;
  return vol === 'plein' ? solveSolid(mesh, mat, relief, 90) : solveShell(domeSurface(mesh, relief), mat, t, 110);
}

function modeBank3(s, mat, P, scale) {
  const L = P.size/scale, h = P.thick/scale, n = s.n, X = s.P, N = s.N, H = P.h3, c0 = Math.sqrt(mat.E1/mat.rho)/L, o = [];
  for (let i = 0; i < n; i++) o.push([(X[3*i]-H[0])**2+(X[3*i+1]-H[1])**2+(X[3*i+2]-H[2])**2, i]); o.sort((a,b) => a[0]-b[0]); const hit = o.slice(0,3); let sw = 0; for (const a of hit) { a[0] = 1/(Math.sqrt(a[0])+.002); sw += a[0]; }
  let a0 = 0, b0 = 0; for (let i = 0; i < n; i++) { const u = X[3*i]+.31*X[3*i+1]; if (u < X[3*a0]+.31*X[3*a0+1]) a0 = i; if (u > X[3*b0]+.31*X[3*b0+1]) b0 = i; }
  const ears = [-.35,.35].map(dx => { const r = new Float64Array(n); for (let i = 0; i < n; i++) r[i] = Math.hypot(X[3*i]-dx-.28, X[3*i+1]+.5, X[3*i+2]-.62); return r; }), fc = s.shell ? AIR_C*AIR_C/(2*Math.PI*h*Math.sqrt(mat.E1/(12*mat.rho))) : 0, out = [];
  for (let k = 0; k < s.nm; k++) { const w = Math.sqrt(Math.max(0,s.lam[k]))*c0, f = w/(2*Math.PI); if (f > 19000) break;
    const ph = s.phi, q = k*n*3, un = i => ph[q+3*i]*N[3*i]+ph[q+3*i+1]*N[3*i+1]+ph[q+3*i+2]*N[3*i+2]; let a = 0; for (const [c,i] of hit) a += c/sw*un(i);
    const kl = w*L/AIR_C, c = [0,0,0,0]; let sn = 0, st = 0; for (let i = 0; i < n; i++) { const v = un(i); sn += v*v*s.aw[i]; st += (ph[q+3*i]**2+ph[q+3*i+1]**2+ph[q+3*i+2]**2)*s.aw[i]; }
    if (P.mic === 'contact') { c[0] = un(a0)*a; c[2] = un(b0)*a; } else for (let e = 0; e < 2; e++) { let re = 0, im = 0; const r = ears[e]; for (let i = 0; i < n; i++) { const g = s.aw[i]*un(i)/r[i], t = kl*r[i]; re += g*Math.cos(t); im += g*Math.sin(t); } c[2*e] = re*a*w; c[2*e+1] = im*a*w; }
    const x = fc ? f/fc : 1e3, rad = x*x/(1+x*x)*(kl*kl/(1+kl*kl)), loss = s.shell ? rad*sn/st/(mat.rho*h) : rad*sn/(2*mat.rho*L), sg = (mat.a0+Math.PI*f*mat.eta+AIR_RHO*AIR_C*loss)/(P.sus||1);
    const wt = w*P.contact/2, u = wt/(Math.PI/2), F = Math.abs(1-u*u) < 1e-3 ? Math.PI/4 : Math.abs(Math.cos(wt)/(1-u*u)); out.push({k, f, sg, c, a, r:c.map(v => a ? v/a : 0), amp:Math.hypot(...c)*F}); }
  return out;
}

/* ---------- peaux tendues : membrane fixée au bord ----------
   Géométrie résolue une fois (k²). Tension, masse d'air, rigidité, fût et pertes sont appliqués ensuite. */
function solveSkin(mesh, want) {
  const n = mesh.X.length, T = mesh.T, p = rcm(n, T), bd = bound(mesh), S = 1/mesh.size, els = [];
  for (let t = 0; t < T.length; t += 3) els.push([T[t],T[t+1],T[t+2]]);
  const {N, first, ptr, A} = profile(n, 1, els.map(e => e.map(i => p[i]))), M = new Float64Array(N), m = new Float64Array(n); let area = 0;
  for (const v of els) { const x = v.map(i => mesh.X[i]*S), y = v.map(i => mesh.Y[i]*S), A2 = (x[1]-x[0])*(y[2]-y[0])-(x[2]-x[0])*(y[1]-y[0]); area += A2/2;
    for (let i = 0; i < 3; i++) { m[v[i]] += A2/6; if (bd[v[i]]) continue; M[p[v[i]]] += A2/6; const a = (i+1)%3, b = (i+2)%3;
      for (let j = 0; j < 3; j++) if (!bd[v[j]] && p[v[j]] <= p[v[i]]) { const c = (j+1)%3, d = (j+2)%3; A[ptr[p[v[i]]]+p[v[j]]-first[p[v[i]]]] += ((y[a]-y[b])*(y[c]-y[d])+(x[b]-x[a])*(x[d]-x[c]))/(2*A2); } } }
  for (let i = 0; i < n; i++) if (bd[i]) A[ptr[p[i]+1]-1] = 1;
  const r = eig(N, first, ptr, A, M, [], want, 2), phi = new Float32Array(r.lam.length*n), pos = new Int32Array(N).fill(-1); r.act.forEach((g,i) => pos[g] = i);
  r.vec.forEach((v,i) => { for (let k = 0; k < n; k++) { const q = pos[p[k]]; phi[i*n+k] = q < 0 ? 0 : v[q]; } });
  const h2 = area*2/Math.sqrt(3)/n; // pas du maillage ; corrige la dispersion des triangles linéaires
  const lam = r.lam.map(l => l*(1+l*h2/16)), vol = lam.map((_,i) => { let s = 0; for (let k = 0; k < n; k++) s += m[k]*phi[i*n+k]; return s; });
  return {n, lam, phi, m, area, nm:lam.length, vol, skin:true};
}

function jacobi(A, n) { // symétrique pleine ; renvoie les vecteurs en colonnes, valeurs sur la diagonale
  const V = new Float64Array(n*n); for (let i = 0; i < n; i++) V[i*n+i] = 1;
  for (let s = 0; s < 12; s++) { let off = 0, dg = 0; for (let i = 0; i < n; i++) { dg += A[i*n+i]**2; for (let j = 0; j < i; j++) off += A[i*n+j]**2; } if (off < 1e-18*dg) break;
    for (let i = 0; i < n-1; i++) for (let j = i+1; j < n; j++) { const a = A[i*n+j]; if (Math.abs(a) < 1e-15*Math.sqrt(dg)) continue; const th = (A[j*n+j]-A[i*n+i])/(2*a), t = Math.sign(th||1)/(Math.abs(th)+Math.sqrt(th*th+1)), c = 1/Math.sqrt(t*t+1), z = t*c;
      for (let k = 0; k < n; k++) { const u = A[k*n+i], v = A[k*n+j]; A[k*n+i] = c*u-z*v; A[k*n+j] = z*u+c*v; } for (let k = 0; k < n; k++) { const u = A[i*n+k], v = A[j*n+k]; A[i*n+k] = c*u-z*v; A[j*n+k] = z*u+c*v; } for (let k = 0; k < n; k++) { const u = V[k*n+i], v = V[k*n+j]; V[k*n+i] = c*u-z*v; V[k*n+j] = z*u+c*v; } } }
  return V; }

/* P en plus : tension (N/m), depth (m, 0 = sans fond). Un objet rétréci de k garde sa forme d'onde : T/k, d/k. */
function modeBankSkin(model, mat, P, scale) {
  const {mesh, sol} = model, n = sol.n, key = JSON.stringify([mat,P.size,P.thick,P.tension,P.depth,P.mic]);
  if (!model.cache || model.cache.key !== key) model.cache = {key, ...skinBase(mesh, sol, mat, P)};
  return skinHit(model, mat, P, scale);
}
function skinBase(mesh, sol, mat, P) { // tout ce qui ne dépend ni du point frappé ni de l'échelle
  const n = sol.n, L = P.size, h = P.thick, Ten = P.tension, d = P.depth, S = 1/mesh.size, sig = mat.rho*h, nu21 = mat.nu*mat.E2/mat.E1, D = Math.sqrt(mat.E1*mat.E2)*h*h*h/(12*(1-mat.nu*nu21));
  const base = []; for (let k = 0; k < sol.nm; k++) { const kk = Math.sqrt(sol.lam[k])/L, s = sig+2*AIR_RHO/kk, w2 = (Ten*kk*kk+D*kk**4)/s; base.push({k, s, w2}); }
  let phi = sol.phi, W2 = base.map(b => b.w2), Sg = base.map(b => b.s), vis = base.map(b => b.k);
  if (d > 0) { // air enfermé : raidit les modes qui changent le volume du fût
    const fcav = AIR_C/(2*Math.max(d,L)), g = base.map((b,i) => sol.vol[i]/(1+(Math.sqrt(b.w2)/(2*Math.PI*fcav))**2)/Math.sqrt(b.s)), mx = Math.max(...g.map(Math.abs)), id = g.map((_,i) => i).filter(i => Math.abs(g[i]) > 2e-3*mx).slice(0,50), q = id.length, A = new Float64Array(q*q), kap = AIR_RHO*AIR_C*AIR_C/(sol.area*d);
    for (let i = 0; i < q; i++) for (let j = 0; j < q; j++) A[i*q+j] = kap*g[id[i]]*g[id[j]]+(i === j ? W2[id[i]] : 0);
    const V = jacobi(A, q); phi = Float32Array.from(sol.phi); W2 = W2.slice(); Sg = Sg.slice();
    for (let c = 0; c < q; c++) { const o = id[c]*n; phi.fill(0, o, o+n); let is = 0, bj = 0; for (let r = 0; r < q; r++) { const v = V[r*q+c]; is += v*v/base[id[r]].s; if (Math.abs(v) > Math.abs(V[bj*q+c])) bj = r; const z = id[r]*n, u = v/Math.sqrt(base[id[r]].s); if (Math.abs(v) > 1e-5) for (let i = 0; i < n; i++) phi[o+i] += u*sol.phi[z+i]; }
      const un = 1/Math.sqrt(is); for (let i = 0; i < n; i++) phi[o+i] *= un; W2[id[c]] = A[c*q+c]; Sg[id[c]] = 1/is; vis[id[c]] = id[bj]; }
  }
  let cx = 0, cy = 0; for (let i = 0; i < n; i++) { cx += sol.m[i]*mesh.X[i]; cy += sol.m[i]*mesh.Y[i]; } cx /= sol.area; cy /= sol.area;
  const pk = [-.2,.2].map(a => nearNodes(mesh, cx+a*mesh.size, cy+.12*mesh.size, 1)[0][1]), X = new Float64Array(n), Y = new Float64Array(n); for (let i = 0; i < n; i++) { X[i] = (mesh.X[i]-cx)*S; Y[i] = (mesh.Y[i]-cy)*S; }
  const ears = [-.35,.35].map(dx => { const r = new Float64Array(n); for (let i = 0; i < n; i++) r[i] = Math.sqrt((X[i]-dx-.2)**2+(Y[i]+.4)**2+.35); return r; });
  const dirs = []; for (const ct of [.89,.55,.2]) for (let a = 0; a < 4; a++) { const st = Math.sqrt(1-ct*ct), f = Math.PI/2*a+ct; dirs.push([st*Math.cos(f), st*Math.sin(f)]); }
  const modes = []; for (let k = 0; k < sol.nm; k++) { const w = Math.sqrt(W2[k]), o = k*n, kl = w*L/AIR_C, c = [0,0,0,0]; let pw = 0;
    for (const [ux,uy] of dirs) { let re = 0, im = 0; for (let i = 0; i < n; i++) { const g = sol.m[i]*phi[o+i], t = kl*(ux*X[i]+uy*Y[i]); re += g*Math.cos(t); im += g*Math.sin(t); } pw += re*re+im*im; } pw *= 2*Math.PI/dirs.length;
    if (P.mic === 'contact') { c[0] = phi[o+pk[0]]; c[2] = phi[o+pk[1]]; } else for (let e = 0; e < 2; e++) { let re = 0, im = 0; const r = ears[e]; for (let i = 0; i < n; i++) { const g = sol.m[i]*phi[o+i]/r[i], t = kl*r[i]; re += g*Math.cos(t); im += g*Math.sin(t); } c[2*e] = re*w; c[2*e+1] = im*w; }
    modes.push({k:vis[k], w, c, s:Sg[k], o, rad:AIR_RHO*w*w*L*L*pw/(8*Math.PI**2*AIR_C*Sg[k])}); }
  return {phi, modes};
}
function nearNodes(mesh, x, y, c) { const o = []; for (let i = 0; i < mesh.X.length; i++) o.push([(mesh.X[i]-x)**2+(mesh.Y[i]-y)**2, i]); o.sort((a,b) => a[0]-b[0]); const r = o.slice(0,c); let s = 0; for (const a of r) { a[0] = 1/(Math.sqrt(a[0])+.002*mesh.size); s += a[0]; } for (const a of r) a[0] /= s; return r; }
function skinHit({mesh, cache}, mat, P, scale) {
  const hit = nearNodes(mesh, P.hx, P.hy, 6), out = [];
  for (const [id,m] of cache.modes.entries()) { const w = m.w*scale, f = w/(2*Math.PI); if (f > 19000) continue; let a = 0; for (const [c,i] of hit) a += c*cache.phi[m.o+i]; a /= m.s; const c = m.c.map(v => v*a);
    const sg = (2+mat.a0*.5+Math.PI*f*mat.eta*.35+m.rad*scale)/(P.sus||1), wt = w*P.contact/2, u = wt/(Math.PI/2), F = Math.abs(1-u*u) < 1e-3 ? Math.PI/4 : Math.abs(Math.cos(wt)/(1-u*u)); out.push({k:m.k, id, f, sg, c, a:a*Math.sqrt(m.s), r:m.c.map(v => v/Math.sqrt(m.s)), amp:Math.hypot(...c)*F}); }
  return out.sort((a,b) => a.f-b.f);
}

// Après la synthèse : timbre (fils métalliques frappés par la peau) puis détente de la tension après le coup
function drumPost(L, R, P) {
  const n = L.length;
  if (P.snare > 0) { let pk = 1e-20; for (let i = 0; i < n; i++) pk = Math.max(pk, Math.abs(L[i])); let s = 4711, env = 0, lo = [0,0], hp = [0,0], lp = 0; const rel = Math.exp(-1/(SR*(.02+.07*P.snare))), g = P.snare*1.5*pk, kh = 1-Math.exp(-2*Math.PI*1700/SR), kl = 1-Math.exp(-2*Math.PI*7500/SR), ks = 1-Math.exp(-2*Math.PI*600/SR);
    for (let i = 0; i < n; i++) { lp += ks*(L[i]-lp); const a = Math.max(0, Math.abs(lp)/pk-.004)**.6; env = a > env ? env+(a-env)*.05 : env*rel+a*(1-rel); const e = g*env*(.55+.45*Math.min(1,a*2)); for (let c = 0; c < 2; c++) { s = (s*16807)%2147483647; const x = s/1073741823.5-1; lo[c] += kl*(x-lo[c]); hp[c] += kh*(lo[c]-hp[c]); const v = e*(lo[c]-hp[c]); if (c) R[i] += v; else L[i] += v; } } }
  if (P.glide > 0) { const g = 2**(P.glide/12)-1, tau = .055*SR, l = L.slice(), r = R.slice(); for (let i = 0; i < n; i++) { const x = i+g*tau*(1-Math.exp(-i/tau)), j = Math.floor(x), u = x-j; if (j+2 >= n || j < 1) { L[i] = j < 1 ? l[i] : 0; R[i] = j < 1 ? r[i] : 0; continue; }
    const cub = y => { const a = y[j-1], b = y[j], c = y[j+1], d = y[j+2]; return b+.5*u*(c-a+u*(2*a-5*b+4*c-d+u*(3*(b-c)+d-a))); }; L[i] = cub(l); R[i] = cub(r); } }
}

/* ---------- scanner : d'un enregistrement aux résonances ----------
   1. repère la frappe ; 2. cherche les pics à trois résolutions ; 3. suit chaque pic pour lire hauteur et extinction ;
   4. ajuste ensemble toutes les amplitudes (moindres carrés) ; 5. recommence sur ce qui reste ; 6. garde le reste du choc comme attaque. */
function fft(re, im) { const n = re.length; for (let i = 1, j = 0; i < n; i++) { let b = n>>1; for (; j&b; b >>= 1) j ^= b; j ^= b; if (i < j) { let t = re[i]; re[i] = re[j]; re[j] = t; t = im[i]; im[i] = im[j]; im[j] = t; } }
  for (let l = 2; l <= n; l <<= 1) { const h = l>>1, c = new Float64Array(h), s = new Float64Array(h); for (let k = 0; k < h; k++) { c[k] = Math.cos(-2*Math.PI*k/l); s[k] = Math.sin(-2*Math.PI*k/l); }
    for (let i = 0; i < n; i += l) for (let k = 0; k < h; k++) { const a = i+k, b = a+h, x = re[b]*c[k]-im[b]*s[k], y = re[b]*s[k]+im[b]*c[k]; re[b] = re[a]-x; im[b] = im[a]-y; re[a] += x; im[a] += y; } } }
function findStrike(x) { // début du choc le plus fort et fin (coup suivant ou bout du fichier)
  const H = 88, n = Math.floor(x.length/H), e = new Float64Array(n); for (let i = 0; i < n; i++) { let s = 0; for (let j = 0; j < H; j++) s += x[i*H+j]**2; e[i] = s; }
  let p = 0; for (let i = 0; i < n; i++) if (e[i] > e[p]) p = i; let a = p; while (a > 0 && p-a < 25 && e[a-1] > e[p]*.004) a--;
  let pk = 0; for (let i = a*H; i < (p+1)*H; i++) pk = Math.max(pk, Math.abs(x[i])); let s = Math.max(0,a*H-H); while (s < (p+1)*H && Math.abs(x[s]) < pk*.06) s++;
  let q = n; const av = (i,k) => { let v = 0; for (let j = 0; j < k; j++) v += e[i+j]||0; return v/k; }; for (let i = p+60; i < n-6; i++) if (av(i,3) > 6*av(i-12,10) && av(i,3) > e[p]*.003) { q = i-2; break; }
  return [s, Math.min(x.length, q*H)]; }
function peaks(x, N, floor) { // fenêtre qui descend depuis le choc, bourrage x2
  const F = 2*N, re = new Float64Array(F), im = new Float64Array(F), m = Math.min(N,x.length); for (let i = 0; i < m; i++) re[i] = x[i]*Math.cos(Math.PI/2*i/m)**2; fft(re, im);
  const h = F>>1, a = new Float64Array(h); let mx = 0; for (let i = 0; i < h; i++) { a[i] = Math.hypot(re[i],im[i])*2/m; if (i*SR/F > 35 && a[i] > mx) mx = a[i]; }
  const W = 48, out = [], lo = Math.ceil(35*F/SR), hi = Math.min(h-4, Math.floor(18000*F/SR)); let med = 0;
  for (let i = lo; i < hi; i++) { if ((i-lo)%24 === 0) { const w = Array.from(a.subarray(Math.max(lo,i-W),i+W)).sort((p,q) => p-q); med = w[Math.floor(w.length*.3)]; }
    if (a[i] > a[i-1] && a[i] >= a[i+1] && a[i] > a[i-2] && a[i] > a[i+2] && a[i] > a[i-4]*1.05 && a[i] > a[i+4]*1.05 && a[i] > mx*floor && a[i] > 3*med) { const l = Math.log(a[i-1]), c = Math.log(a[i]), r = Math.log(a[i+1]); out.push({f:(i+.5*(l-r)/(l-2*c+r))*SR/F, a:a[i], N}); } }
  return out; }
function track(x, c, noise) { // hauteur et extinction d'un pic, par démodulation
  const w0 = 2*Math.PI*c.f/SR, L = Math.min(x.length>>1, c.N >= 32768 ? 3500 : c.N >= 8192 ? 1400 : 600), hop = L>>2, n = Math.min(240, Math.floor((x.length-L)/hop)), A = [], Ph = []; if (n < 4) return null;
  const win = Float64Array.from({length:L}, (_,i) => .5-.5*Math.cos(2*Math.PI*(i+.5)/L)), k0 = Math.cos(w0), k1 = Math.sin(w0); let low = 1e9, last = 0;
  for (let t = 0; t < n; t++) { let re = 0, im = 0, cr = Math.cos(w0*t*hop), ci = -Math.sin(w0*t*hop); for (let i = 0, o = t*hop; i < L; i++) { const v = win[i]*x[o+i]; re += v*cr; im += v*ci; const z = cr*k0+ci*k1; ci = ci*k0-cr*k1; cr = z; }
    const a = 2*Math.hypot(re,im)/L; let p = Math.atan2(im,re); if (t) p -= 2*Math.PI*Math.round((p-Ph[t-1])/(2*Math.PI)); A.push(a); Ph.push(p); }
  let mx = Math.max(...A.slice(0,4)); let e = 0; while (e < n && A[e] > Math.max(noise*2.2, mx*.012)) e++; e = Math.max(4,e);
  let sw = 0, st = 0, sa = 0, sp = 0, stt = 0, sta = 0, stp = 0; for (let t = 0; t < e; t++) { const w = Math.min(1,A[t]/mx)+.05, l = Math.log(A[t]+1e-12); sw += w; st += w*t; sa += w*l; sp += w*Ph[t]; stt += w*t*t; sta += w*t*l; stp += w*t*Ph[t]; }
  const D = sw*stt-st*st, T = hop/SR, sg = -(sw*sta-st*sa)/D/T, f = c.f+(sw*stp-st*sp)/D/T/(2*Math.PI); if (!(sg > -1) || Math.abs(f-c.f) > SR/c.N*2.5) return null; return {f, sg:Math.max(.25,sg)}; }
function fitAmps(ms, xs, N) { // colonnes : r^n sin, r^n cos ; matrice en forme close
  const M = ms.length, n = 2*M, G = new Float64Array(n*n), z = ms.map(m => [-m.sg/SR, 2*Math.PI*m.f/SR]);
  const geo = (a,b) => { const p = Math.exp(a), c = p*Math.cos(b), s = p*Math.sin(b), P = Math.exp(a*N), nr = 1-P*Math.cos(b*N), ni = -P*Math.sin(b*N), dr = 1-c, di = -s, q = dr*dr+di*di+1e-300; return [(nr*dr+ni*di)/q, (ni*dr-nr*di)/q]; };
  for (let i = 0; i < M; i++) for (let j = 0; j <= i; j++) { const a = z[i][0]+z[j][0], [pr,pi] = geo(a, z[i][1]+z[j][1]), [mr,mi] = geo(a, z[i][1]-z[j][1]), set = (p,q,v) => { G[p*n+q] = v; G[q*n+p] = v; }; set(2*i,2*j,.5*(mr-pr)); set(2*i+1,2*j+1,.5*(mr+pr)); set(2*i,2*j+1,.5*(pi+mi)); set(2*i+1,2*j,.5*(pi-mi)); }
  const B = xs.map(x => { const b = new Float64Array(n); ms.forEach((m,k) => { const r = Math.exp(z[k][0]), a = r*Math.cos(z[k][1]), s = r*Math.sin(z[k][1]); let c = 1, d = 0, u = 0, v = 0; for (let i = 0; i < N; i++) { u += d*x[i]; v += c*x[i]; const t = a*c-s*d; d = s*c+a*d; c = t; } b[2*k] = u; b[2*k+1] = v; }); return b; });
  for (let i = 0; i < n; i++) G[i*n+i] = G[i*n+i]*1.0005+1e-9;
  for (let i = 0; i < n; i++) for (let j = 0; j <= i; j++) { let s = G[i*n+j]; for (let k = 0; k < j; k++) s -= G[i*n+k]*G[j*n+k]; G[i*n+j] = i === j ? Math.sqrt(Math.max(1e-12,s)) : s/G[j*n+j]; }
  for (const b of B) { for (let i = 0; i < n; i++) { let s = b[i]; for (let k = 0; k < i; k++) s -= G[i*n+k]*b[k]; b[i] = s/G[i*n+i]; } for (let i = n-1; i >= 0; i--) { let s = b[i]; for (let k = i+1; k < n; k++) s -= G[k*n+i]*b[k]; b[i] = s/G[i*n+i]; } }
  ms.forEach((m,k) => { const [l,r] = [B[0],B[B.length-1]]; m.c = [l[2*k],l[2*k+1],r[2*k],r[2*k+1]]; m.a = Math.hypot(...m.c); }); }
function rest(ms, x, ch, N) { const y = Float64Array.from(x.subarray(0,N)); for (const m of ms) { const r = Math.exp(-m.sg/SR), w = 2*Math.PI*m.f/SR, a = r*Math.cos(w), s = r*Math.sin(w), u = m.c[2*ch], v = m.c[2*ch+1]; let c = 1, d = 0; for (let i = 0; i < N; i++) { y[i] -= u*d+v*c; const t = a*c-s*d; d = s*c+a*d; c = t; } } return y; }
const lossOf = (m,f) => m.a0+Math.PI*f*m.eta;
function scan(L, R) {
  const n0 = L.length, stereo = R && R.some((v,i) => Math.abs(v-L[i]) > 1e-4), chs = stereo ? [L,R] : [L], mono = new Float64Array(n0); for (let i = 0; i < n0; i++) mono[i] = stereo ? .5*(L[i]+R[i]) : L[i];
  let pk = 0; for (const v of mono) pk = Math.max(pk, Math.abs(v)); if (pk < .002) return {error:'silence'};
  let lp = 0; const hp = Math.exp(-2*Math.PI*25/SR); const cut = x => { let a = 0, b = 0; return Float64Array.from(x, v => { const y = hp*(b+v-a); a = v; b = y; return y; }); };
  const m1 = cut(mono), [s, e0] = findStrike(m1), e = Math.min(e0, s+SR*5); if (e-s < 2500) return {error:'court'};
  const x = m1.subarray(s,e), X = stereo ? chs.map(c => cut(c).subarray(s,e)) : [x]; let ns = 0; { const a = s > 3000 ? m1.subarray(Math.max(0,s-9000),s-400) : m1.subarray(Math.max(s,e-3000),e); for (const v of a) ns += v*v; ns = Math.sqrt(ns/a.length); }
  let ms = [], cur = x; const N = Math.min(x.length, SR*2);
  for (let pass = 0; pass < 3; pass++) { const fl = [.0012,.004,.004][pass], cand = []; for (const W of [32768,8192,2048]) { if (W > cur.length*1.5) continue; for (const p of peaks(cur, W, fl)) if (![...cand,...ms].some(q => Math.abs(q.f-p.f) < 1.6*SR/W)) cand.push(p); }
    cand.sort((a,b) => b.a-a.a); for (const c of cand.slice(0,150-ms.length)) { const t = track(cur, c, ns*Math.sqrt(6/(c.N >= 32768 ? 3500 : c.N >= 8192 ? 1400 : 600))); if (t && t.f > 30 && t.f < 18500 && !ms.some(q => Math.abs(q.f-t.f) < .4+.12*Math.min(q.sg,t.sg)/Math.PI)) ms.push(t); }
    if (!ms.length) return {error:'rien'}; fitAmps(ms, X, N); const top = Math.max(...ms.map(m => m.a)); ms = ms.filter(m => m.a > top*7e-4); fitAmps(ms, X, N); cur = stereo ? rest(ms, X[0], 0, x.length).map((v,i,_) => v) : rest(ms, x, 0, x.length); if (stereo) { const r = rest(ms, X[1], 1, x.length); for (let i = 0; i < cur.length; i++) cur[i] = .5*(cur[i]+r[i]); } }
  ms.sort((a,b) => b.a-a.a); ms = ms.slice(0,110); fitAmps(ms, X, N);
  const pw = v => { let q = 0; for (let i = 0; i < N; i++) q += v[i]*v[i]; return q; }; let left = rest(ms, x, 0, N), err = pw(left);
  if (!stereo) for (let it = 0; it < 4; it++) { // chaque mode est remesuré seul, les autres étant retirés
    const nw = ms.map(m => { const y = left.slice(), n = N, r = Math.exp(-m.sg/SR), w = 2*Math.PI*m.f/SR, a = r*Math.cos(w), b = r*Math.sin(w); let c = 1, d = 0; for (let i = 0; i < n; i++) { y[i] += m.c[0]*d+m.c[1]*c; const t = a*c-b*d; d = b*c+a*d; c = t; }
      const t = track(y, {f:m.f, N:m.sg > 45 ? 2048 : m.sg > 10 ? 8192 : 32768}, ns*.08); return t && Math.abs(t.f-m.f) < 2+m.sg*.15 ? {f:t.f, sg:Math.sqrt(t.sg*m.sg)} : {f:m.f, sg:m.sg}; });
    fitAmps(nw, X, N); const l2 = rest(nw, x, 0, N), e2 = pw(l2); if (e2 > err*.995) break; ms = nw; left = l2; err = e2; }
  ms.sort((a,b) => a.f-b.f);
  const T = Math.min(x.length, 4000), rs = rest(ms, x, 0, N), res = Array.from({length:T}, (_,i) => rs[i]*(i < 1300 ? 1 : .5+.5*Math.cos(Math.PI*(i-1300)/(T-1300)))); let p2 = 0, er = 0, en = 0; for (let i = 0; i < N; i++) { er += rs[i]**2; en += x[i]**2; }
  for (const v of x) p2 = Math.max(p2, Math.abs(v)); const g = 1/p2, top = Math.max(...ms.map(m => m.a));
  // matière la plus proche d'après l'extinction des modes principaux
  let best = null, bd = 1e9; for (const [k,m] of Object.entries(MATERIALS)) { if (k === 'peau' || k === 'mylar') continue; let d = 0, w = 0; for (const q of ms) { const v = Math.sqrt(q.a/top); if (v < .1) continue; d += v*Math.abs(Math.log(q.sg/lossOf(m,q.f))); w += v; } if (d/w < bd) { bd = d/w; best = k; } }
  if (1-er/en < .2) return {error:'flou'}; const sig = (v,k) => +v.toPrecision(k); return {src:best, match:1-er/en, len:(e-s)/SR, modes:ms.map(m => [sig(m.f,7), sig(m.sg,4), ...m.c.map(v => sig(v*g,4))]), res:res.map(v => Math.round(v*g*32767))};
}
const scanSpeed = (sc, mat, P, scale) => scale/P.size*Math.sqrt(mat.E1/mat.rho/(MATERIALS[sc.src].E1/MATERIALS[sc.src].rho));
function modeBankScan(sc, mat, P, scale) { // même objet, autre matière ou autre taille ; P.size : 1 = taille réelle
  const s = scanSpeed(sc, mat, P, scale), src = MATERIALS[sc.src], out = []; sc.modes.forEach(([f0,g0,...c],k) => { const f = f0*s; if (f > 19000) return; const w = 2*Math.PI*f, wt = w*P.contact/2, u = wt/(Math.PI/2), F = Math.abs(1-u*u) < 1e-3 ? Math.PI/4 : Math.abs(Math.cos(wt)/(1-u*u)); out.push({k, f, sg:g0*lossOf(mat,f)/lossOf(src,f0)/(P.sus||1), c, a:1, r:c, amp:Math.hypot(...c)*F}); }); return out; }
function addAttack(L, R, res, rate, g) { for (let i = 0; i < L.length; i++) { const x = i*rate, j = Math.floor(x); if (j+1 >= res.length) break; const v = g*(res[j]+(res[j+1]-res[j])*(x-j))/32767; L[i] += v; R[i] += v; } }

/* ---------- la forme comme effet ----------
   Un son remplace le coup : il pousse l'objet au point touché, l'objet répond par toutes ses résonances. */
let INPUT = null; const IN_MAX = 20;
function demo(name) { // sons de départ, fabriqués ici
  const len = name === 'souffle' ? 5 : 4.8, n = Math.round(len*SR), x = new Float32Array(n); let s = 1234; const N = () => (s = s*16807%2147483647)/1073741823.5-1;
  if (name === 'rythme') { const st = .15, hit = (t,g,k) => { const o = Math.round(t*SR); let p = 0, h = 0, q = 0; for (let i = 0; i < SR*.28 && o+i < n; i++) { const u = i/SR; if (k === 0) { p += 2*Math.PI*(48+130*Math.exp(-u*45))/SR; x[o+i] += g*Math.sin(p)*Math.exp(-u*14); } else { const v = N(), y = v-h; h = v; q += (y-q)*(k === 1 ? .45 : .95); x[o+i] += g*(q*Math.exp(-u*(k === 1 ? 24 : 75))*.6+(k === 1 ? .5*Math.sin(2*Math.PI*190*u)*Math.exp(-u*32) : 0)); } } };
    for (let b = 0; b < 32; b++) { const q = b%16; if ([0,3,8,10].includes(q)) hit(b*st,.9,0); if (q === 4 || q === 12 || b === 31) hit(b*st,.8,1); hit(b*st,b%2 ? .18 : .32,2); } }
  else if (name === 'accords') [[45,57,60,64],[41,57,60,65],[48,55,60,64],[43,55,59,62]].forEach((c,k) => c.forEach((m,j) => { const f = 440*2**((m-69)/12), o = Math.round((k*1.2+j*.035)*SR); for (let i = 0; i < SR*1.15 && o+i < n; i++) { const u = i/SR; let v = 0; for (let h = 1; h < 9; h++) v += Math.sin(2*Math.PI*f*h*u)/h*Math.exp(-u*h*1.6); x[o+i] += .16*v*Math.min(1,u*300)*Math.min(1,(1.15-u)*20); } }));
  else { let a = 0, b = 0; for (let i = 0; i < n; i++) { const u = i/n, k = .02+.35*Math.sin(Math.PI*u)**2; a += k*(N()-a); b += .01*(a-b); x[i] = (a-b)*Math.sin(Math.PI*u)**1.5*(.75+.25*Math.sin(2*Math.PI*1.3*i/SR)); } }
  return x; }
function setInput(d) { let L, R; if (d.preset) L = R = demo(d.preset); else { L = d.L; R = d.R || d.L; let a = 0; let pk = 0; for (const c of [L,R]) for (const v of c) pk = Math.max(pk, Math.abs(v)); if (pk < .002) return {error:'silence'}; while (a < L.length-2000 && Math.abs(L[a])+Math.abs(R[a]) < pk*.02) a++; a = Math.max(0,a-200); L = L.slice(a,a+IN_MAX*SR); R = R.slice(a,a+IN_MAX*SR); }
  let pk = 1e-9; for (const c of [L,R]) for (const v of c) pk = Math.max(pk, Math.abs(v)); const g = .9/pk; L = L.map(v => v*g); R = R === L ? L : R.map(v => v*g); const n = L.length, m = new Float32Array(n), F = Math.min(400,n>>2); let p = 0;
  for (let i = 0; i < n; i++) { const f = i > n-F ? (n-i)/F : 1, v = .5*(L[i]+R[i])*f; m[i] = v; } INPUT = {L, R, m}; return {len:n/SR}; }
function drive(contact) { const nc = Math.max(1, Math.round(contact*SR)), x = INPUT.m; if (nc < 2) return x; // le maillet devient la douceur du contact : deux moyennes glissantes
  let y = Float64Array.from(x); for (let k = 0; k < 2; k++) { const w = Math.max(1,nc>>1), z = new Float64Array(y.length); let a = 0; for (let i = 0; i < y.length; i++) { a += y[i]-(i >= w ? y[i-w] : 0); z[i] = a/w; } y = z; } return y; }
function mixDry(L, R, mix) { let a = 0, b = 0; const n = Math.min(L.length, INPUT.L.length); for (let i = 0; i < n; i++) { a += INPUT.L[i]**2+INPUT.R[i]**2; b += L[i]**2+R[i]**2; }
  const w = Math.sqrt(a/(b+1e-20))*Math.sin(Math.PI/2*mix), d = Math.cos(Math.PI/2*mix); for (let i = 0; i < L.length; i++) { L[i] = L[i]*w+(i < n ? d*INPUT.L[i] : 0); R[i] = R[i]*w+(i < n ? d*INPUT.R[i] : 0); } }

/* ---------- du modèle au son ---------- */

/* P : size (m, plus grande dimension), thick (m), sus (durée, 1 = réelle), contact (s), mic 'air'|'contact', hx,hy (pixels du masque)
   scale : 1 = objet réel ; k = objet entier rétréci de k (fréquences × k) */
function modeBank(model, mat, P, scale) {
  if (model.scan) return modeBankScan(model.scan, mat, P, scale);
  if (model.sol && model.sol.skin) return modeBankSkin(model, mat, P, scale);
  if (model.vol) return modeBank3(model.vol, mat, P, scale);
  const {mesh, sol} = model, L = P.size/scale, h = P.thick/scale, S = 1/mesh.size, n = sol.n;
  const nu21 = mat.nu*mat.E2/mat.E1, Dd = mat.E1*h*h/(12*(1-mat.nu*nu21)*mat.rho), G = mat.G || mat.E1/(2*(1+mat.nu));
  // frappe : moyenne pondérée des nœuds proches (zone de contact)
  const near = (hx,hy) => { let o = []; for (let i = 0; i < n; i++) o.push([(mesh.X[i]-hx)**2+(mesh.Y[i]-hy)**2, i]); o.sort((a,b) => a[0]-b[0]); o = o.slice(0,3); let s = 0; for (const a of o) { a[0] = 1/(Math.sqrt(a[0])+.05*mesh.size/30); s += a[0]; } for (const a of o) a[0] /= s; return o; };
  const hit = near(P.hx, P.hy);
  let cx = 0, cy = 0; for (let i = 0; i < n; i++) { cx += sol.m[i]*mesh.X[i]; cy += sol.m[i]*mesh.Y[i]; } cx /= sol.area; cy /= sol.area;
  let pk; if (P.mic === 'contact') { let a = 0, b = 0; for (let i = 0; i < n; i++) { const u = mesh.X[i]+.31*mesh.Y[i]; if (u < mesh.X[a]+.31*mesh.Y[a]) a = i; if (u > mesh.X[b]+.31*mesh.Y[b]) b = i; } pk = [a,b]; }
  const ears = [-.35,.35].map(dx => { const r = new Float64Array(n); for (let i = 0; i < n; i++) { const x = (mesh.X[i]-cx)*S-dx, y = (mesh.Y[i]-cy)*S-.12; r[i] = Math.sqrt(x*x+y*y+.3); } return r; });
  const fc = AIR_C*AIR_C/(2*Math.PI*Math.sqrt(Dd)), out = [];
  for (let k = 0; k < sol.nm; k++) {
    const sl = Math.sqrt(Math.max(sol.lam[k],0)), k2 = sl/(L*L); let w = k2*Math.sqrt(Dd);
    w /= Math.sqrt(1+k2*h*h/12*(1+mat.E1/((1-mat.nu*nu21)*.86*G))); // cisaillement et inertie (Mindlin)
    const f = w/(2*Math.PI); if (f > 19000) break;
    let a = 0; for (const [c,i] of hit) a += c*sol.phi[k*n+i];
    const kl = w*L/AIR_C, c = [0,0,0,0];
    if (pk) { for (let e = 0; e < 2; e++) c[2*e] = sol.phi[k*n+pk[e]]*a; }
    else for (let e = 0; e < 2; e++) { let re = 0, im = 0; const r = ears[e], o = k*n; for (let i = 0; i < n; i++) { const g = sol.m[i]*sol.phi[o+i]/r[i], t = kl*r[i]; re += g*Math.cos(t); im += g*Math.sin(t); } c[2*e] = re*a*w; c[2*e+1] = im*a*w; }
    const x = f/fc, rad = x*x/(1+x*x)*(kl*kl/(1+kl*kl));
    const sg = (mat.a0+Math.PI*f*mat.eta+AIR_RHO*AIR_C*rad/(mat.rho*h))/(P.sus||1);
    const wt = w*P.contact/2, u = wt/(Math.PI/2), F = Math.abs(1-u*u) < 1e-3 ? Math.PI/4 : Math.abs(Math.cos(wt)/(1-u*u));
    out.push({k, f, sg, c, a, r:c.map(v => a ? v/a : 0), amp:Math.hypot(c[0],c[1],c[2],c[3])*F});
  }
  return out;
}

/* ---------- les objets qui se touchent ----------
   P.touch : {type 'billes'|'chaine'|'butee'|'second', n, mass, free, mat, size}. La masse de l'objet vaut 1.
   Chaque contact est un choc bref : la vitesse relative s'inverse avec une perte (restitution), l'impulsion se partage selon les masses.
   Aucun choc ne peut créer d'énergie, donc le calcul reste stable. La dureté filtre les modes trop rapides pour le contact. */
const TOUCHERS = {acier:[4e-5,.8], bronze:[5e-5,.75], alu:[5e-5,.7], verre:[4.5e-5,.85], ceramique:[5e-5,.75], granit:[6e-5,.65], ardoise:[7e-5,.55], glace:[9e-5,.5], palissandre:[1.6e-4,.55], epicea:[2.4e-4,.45], plexi:[1.8e-4,.6], peau:[6e-4,.35], mylar:[4e-4,.4], caoutchouc:[1.3e-3,.45]};
function shapeOf(model, m) { // participation brute d'un mode en chaque nœud, et sa norme (masse modale)
  if (model.scan) { const h = i => { const v = Math.sin((m.k+1)*12.9898+i*78.233)*43758.5453; return (v-Math.floor(v))*6.2832; }; return {at:i => i < 0 ? 1 : Math.SQRT2*Math.sin(h(i)), nrm:1}; }
  let n, at, w, sq; if (model.vol) { const s = model.vol, q = m.k*s.n*3, p = s.phi, N = s.N; n = s.n; w = s.aw; at = i => p[q+3*i]*N[3*i]+p[q+3*i+1]*N[3*i+1]+p[q+3*i+2]*N[3*i+2]; sq = i => p[q+3*i]**2+p[q+3*i+1]**2+p[q+3*i+2]**2; }
  else if (model.sol.skin) { const c = model.cache.modes[m.id], p = model.cache.phi, g = 1/Math.sqrt(c.s); n = model.sol.n; w = model.sol.m; at = i => p[c.o+i]*g; sq = i => at(i)**2; }
  else { const p = model.sol.phi, o = m.k*model.sol.n; n = model.sol.n; w = model.sol.m; at = i => p[o+i]; sq = i => p[o+i]**2; }
  let a = 0, b = 0; for (let i = 0; i < n; i++) { a += w[i]*sq(i); b += w[i]; } return {at, nrm:Math.sqrt(a/b)||1}; }
function touchPoints(model, type, n) { if (model.scan) return Array.from({length:n}, (_,i) => i+1);
  const v = model.vol, X = i => v ? v.P[3*i] : model.mesh.X[i], Y = i => v ? v.P[3*i+1] : model.mesh.Y[i], N = v ? v.n : model.sol.n; let x0 = 1e9, x1 = -1e9, y0 = 1e9, y1 = -1e9; for (let i = 0; i < N; i++) { x0 = Math.min(x0,X(i)); x1 = Math.max(x1,X(i)); y0 = Math.min(y0,Y(i)); y1 = Math.max(y1,Y(i)); }
  const S = Math.max(x1-x0,y1-y0), out = []; for (let j = 0; j < n; j++) { const t = (j+.5)/n, a = j*2.39996, r = Math.sqrt(t)*.44; const [tx,ty] = type === 'chaine' ? [x0+(x1-x0)*(.12+.76*t), (y0+y1)/2+S*.09*Math.sin(t*5)] : n === 1 ? [(x0+x1)/2+S*.17,(y0+y1)/2+S*.1] : [(x0+x1)/2+(x1-x0)*r*Math.cos(a), (y0+y1)/2+(y1-y0)*r*Math.sin(a)];
    let b = 0, bd = 1e9; for (let i = 0; i < N; i++) { const d = (X(i)-tx)**2+(Y(i)-ty)**2-(v ? v.P[3*i+2]*.02*S : 0); if (d < bd) { bd = d; b = i; } } out.push(b); } return out; }
function touchSetup(model, mat, P, scale, bank, mo) {
  const T = P.touch, [tc,e0] = TOUCHERS[T.mat], [ta,ea] = TOUCHERS[Object.keys(MATERIALS).find(k => MATERIALS[k] === mat)] || [tc,e0], tq = (tc+ta*.5)*Math.cbrt(1/scale), e = Math.sqrt(e0*ea)*(T.type === 'chaine' ? .45 : T.type === 'butee' ? .75 : 1), pts = touchPoints(model, T.type, T.n);
  const side = (mod, bk) => { const top = Math.max(...bk.map(m => m.amp)), use = bk.filter(m => m.f > 20).sort((a,b) => b.amp-a.amp).slice(0,110), M = use.length, pn = mod === model ? pts : touchPoints(mod, T.type, T.n), phi = pn.map(() => new Float64Array(M)), a = new Float64Array(M), r = [];
    use.forEach((m,k) => { const s = shapeOf(mod, m), F = 1/(1+(2*Math.PI*m.f*tq/3)**2), lim = v => Math.max(-6,Math.min(6,v/s.nrm)); a[k] = lim(m.a); r.push(m.r.map(v => v*s.nrm)); pn.forEach((p,j) => { phi[j][k] = lim(s.at(p))*F; }); });
    return {M, use, phi, a, r, X:new Float64Array(M), Y:new Float64Array(M), W:phi.map(p => { let s = 0; for (const v of p) s += v*v; return s; })}; };
  const A = side(model, bank); let B = null, m2 = 0;
  if (T.type === 'second') { const mb = MATERIALS[T.mat], other = mb === mat ? model : model.alt(T.mat), bb = modeBank(other, mb, model.scan ? P : P, scale/T.size); if (bb.length) B = side(other, bb); m2 = Math.min(20,mb.rho/mat.rho*T.size**3); }
  return {T, A, B, e, pts, m2, pairs:mo && new Map(mo.pairs.map(p => [p.i,p]))}; }
function renderTouch(S, P, L, R, ex, ne) {
  const {T, A, B, e, m2} = S, n = L.length, J = T.n, H = 1/SR, M = P.morph && S.pairs ? P.morph : null, cur = M && morphCurve(M, n), g = T.type === 'second' ? 1.5+40*(1-T.free)**2 : (T.type === 'chaine' ? 6 : 2.5)+60*(1-T.free)**3;
  const rot = (s,k,f,sg) => { const r = Math.exp(-sg/SR), w = 2*Math.PI*f/SR; s.ca[k] = r*Math.cos(w); s.sa[k] = r*Math.sin(w); s.iw[k] = 1/(2*Math.PI*f); };
  for (const s of [A,B]) if (s) { s.ca = new Float64Array(s.M); s.sa = new Float64Array(s.M); s.iw = new Float64Array(s.M); s.rr = [0,1,2,3].map(c => Float64Array.from(s.r, v => v[c])); s.use.forEach((m,k) => rot(s,k,m.f,m.sg)); }
  // force du geste : la surface atteint 1 m/s au plus vif
  let V = 1; { const K = Math.min(A.M,24), x = new Float64Array(K), y = new Float64Array(K); let pk = 1e-12; const N = Math.min(n, ne+2000); for (let i = 0; i < N; i++) { let v = 0; for (let k = 0; k < K; k++) { const t = A.ca[k]*x[k]-A.sa[k]*y[k]+(i < ne ? ex[i]*A.a[k] : 0); y[k] = A.sa[k]*x[k]+A.ca[k]*y[k]; x[k] = t; v += A.phi[0][k]*t; } v = Math.abs(v); if (v > pk) pk = v; } V = Math.min(1e6, 1/pk); if (P.gesture !== 'frapper') V *= .6; }
  const fixed = T.type === 'butee', one = T.type === 'second', im = fixed ? 0 : one ? 1/m2 : J/T.mass, gap = fixed ? 2e-6*400**T.free : 0, z = new Float64Array(J).fill(gap), v = new Float64Array(J), bd = new Float64Array(J).fill(1e9); let dirty = true, z2 = 0, v2 = 0, hits = 0, lp = [0,0], hp = [0,0], quiet = 0, peak = 0;
  const {X,Y,ca,sa,iw,a} = A, lost = new Float64Array(A.M); let ga = new Float64Array(A.M).fill(1), reach = 0, evi = 0; const dot = (p,q,w,N) => { let s = 0; if (w) for (let k = 0; k < N; k++) s += p[k]*q[k]*w[k]; else for (let k = 0; k < N; k++) s += p[k]*q[k]; return s; };
  for (let i = 0; i < n; i++) {
    if (i%BLK === 0) { dirty = true; const b = i/BLK;
      if (M) { const p = cur.pos[b], q = cur.brk[b]; reach = Math.max(reach,p); for (let k = 0; k < A.M; k++) { const m = S.pairs.get(midOf(A.use[k])); if (!m) continue; const h = Math.sin((m.i+1)*91.7)*.5+.5, sg = m.s0*Math.exp(Math.log(m.s1/m.s0)*p), f = Math.min(20000,m.f0*Math.exp(Math.log(m.f1/m.f0)*p)*(1-M.crack*(.04+.3*h)*q)); rot(A,k,f,sg*(1+5*M.crack*q));
          for (let c = 0; c < 4; c++) A.rr[c][k] = f > 19500 ? 0 : A.r[k][c]+(m.r1[c]*(A.r[k][c] ? A.r[k][c]/(m.r0[c]||1e30) : 0)-A.r[k][c])*p;
          if (P.gesture === 'frapper') { const up = m.s1 < m.s0; lost[k] += (sg-Math.min(m.s0,m.s1))*BLK/SR; const l = Math.min(2.5,lost[k]), G = Math.exp(Math.max(0,l-Math.min(l*(up ? 1-p : p)**2, up || M.loop ? 3.2/(reach+.001) : 1e9))), u = G/ga[k]; ga[k] = G; X[k] *= u; Y[k] *= u; } }
        while (evi < cur.ev.length && cur.ev[evi].b <= b) { const E = cur.ev[evi++]; for (let k = 0; k < A.M; k++) X[k] += .25*M.crack*E.v*Math.sin(E.seed*.137+k*3.7+k*k*.61)*A.use[k].amp/A.use[0].amp; } } }
    let l = 0, r = 0; const u = i < ne ? ex[i]*V : 0, [c0,c1,c2,c3] = A.rr;
    for (let k = 0; k < A.M; k++) { const t = ca[k]*X[k]-sa[k]*Y[k]+u*a[k], y = sa[k]*X[k]+ca[k]*Y[k]; X[k] = t; Y[k] = y; l += c0[k]*y+c1[k]*t; r += c2[k]*y+c3[k]*t; }
    if (one && B) { const {X:x,Y:yy,ca:c,sa:s,rr:[d0,d1,d2,d3]} = B; for (let k = 0; k < B.M; k++) { const t = c[k]*x[k]-s[k]*yy[k], y = s[k]*x[k]+c[k]*yy[k]; x[k] = t; yy[k] = y; l += d0[k]*y+d1[k]*t; r += d2[k]*y+d3[k]*t; } v2 -= g*H; z2 += v2*H; }
    if (dirty) { for (let j = 0; j < J; j++) { let s = 0; const p = A.phi[j]; for (let k = 0; k < A.M; k++) s += Math.abs(p[k])*Math.sqrt(X[k]*X[k]+Y[k]*Y[k])*iw[k]; if (one && B) { const q = B.phi[j]; for (let k = 0; k < B.M; k++) s += Math.abs(q[k])*Math.sqrt(B.X[k]**2+B.Y[k]**2)*B.iw[k]; } bd[j] = s*1.05+Math.abs(u)*BLK*H*8+1e-9; } dirty = false; }
    for (let j = 0; j < J; j++) { if (!fixed && !one) { v[j] -= g*H; z[j] += v[j]*H; } const zj = one ? z2 : z[j]; if (zj > bd[j]) continue;
      const p = A.phi[j], h = dot(p,Y,iw,A.M)-(one && B ? dot(B.phi[j],B.Y,B.iw,B.M) : 0); if (h <= zj) continue;
      const vb = one ? v2+(B ? dot(B.phi[j],B.X,null,B.M) : 0) : v[j], rel = vb-dot(p,X,null,A.M);
      if (rel < 0) { const c = rel > -.012 ? 0 : e, q = -(1+c)*rel/(im+A.W[j]+(one && B ? B.W[j]/m2 : 0)); for (let k = 0; k < A.M; k++) X[k] -= q*p[k]; if (one) { v2 += q*im; if (B) for (let k = 0; k < B.M; k++) B.X[k] += q*im*B.phi[j][k]; } else v[j] += q*im; if (rel < -.012) { hits++; dirty = true; } }
      if (!fixed && !one) z[j] = h; }
    // retire l'appui permanent des objets posés
    hp[0] += .003*(l-hp[0]); hp[1] += .003*(r-hp[1]); L[i] = l-hp[0]; R[i] = r-hp[1]; const o = Math.abs(L[i])+Math.abs(R[i]); if (o > peak) peak = o; quiet = i > ne && o < peak*1e-5 ? quiet+1 : 0; if (quiet > 6000 && !(M && i < (M.t0+M.dur)*SR)) break;
  }
  S.hits = hits;
}

/* ---------- métamorphose ----------
   P.morph : {mat, t0, dur, size, crack, loop, keep}. L'objet passe continûment d'un jeu de modes (matière A) à un autre (matière B, taille x size).
   Les modes sont suivis par rang : quand un paramètre change lentement, chaque mode garde son rang. L'action E/f de chaque mode se conserve,
   d'où une amplitude en 1/sqrt(f). Choix musical, non physique : ce que la matière la plus sourde a absorbé est rendu quand la plus sonore
   prend le dessus, sinon le bois s'éteint avant de devenir métal. La fissure lâche des chocs brefs, abaisse les fréquences par à-coups et augmente les pertes. */
const midOf = m => m.id === undefined ? m.k : m.id;
function morphBank(model, mat, P, scale, A) {
  const M = P.morph, mb = M.mat && MATERIALS[M.mat] || mat, other = mb === mat ? model : model.alt(M.mat); let sb = scale/M.size, B = modeBank(other, mb, P, sb);
  if (!B.length || !A.length) return null;
  const pa = A[pitchMode(A)], find = b => b.find(m => midOf(m) === midOf(pa)) || b[pitchMode(b)];
  if (M.keep && mb !== mat) for (let i = 0; i < 2; i++) { const z = pa.f/M.size/find(B).f; if (Math.abs(z-1) < .002) break; sb *= z; const b = modeBank(other, mb, P, sb); if (!b.length) break; B = b; }
  const a = new Map(A.map(m => [midOf(m),m])), b = new Map(B.map(m => [midOf(m),m])), rt = []; for (const [i,m] of a) if (b.has(i)) rt.push(b.get(i).f/m.f); rt.sort((x,y) => x-y);
  const q = rt.length ? rt[rt.length>>1] : 1, top = b => b.reduce((v,m) => Math.max(v,m.amp), 1e-30), lev = top(A)/top(B), pairs = [];
  for (const i of new Set([...a.keys(),...b.keys()])) { const x = a.get(i), y = b.get(i), z = [0,0,0,0];
    const u = x || {f:y.f/q, sg:y.sg, c:z, amp:0}, v = y || {f:x.f*q, sg:x.sg, c:z, amp:0}, g = lev*Math.sqrt(Math.min(8,u.f/v.f)); pairs.push({i, f0:u.f, f1:v.f, s0:u.sg, s1:v.sg, c0:u.c, c1:v.c.map(t => t*g), r0:u.r||z, r1:(v.r||z).map(t => t*g), amp:Math.max(u.amp,v.amp*g), hard:Math.sqrt((u.amp+v.amp)/(Math.hypot(...u.c)+Math.hypot(...v.c)||1))}); }
  return {pairs, to:find(B).f};
}
const BLK = 16;
function morphCurve(M, n) { // avancement 0..1 par bloc, chocs de fissure, part cassée
  const nb = Math.ceil(n/BLK)+2, pos = new Float32Array(nb), brk = new Float32Array(nb), ev = [], D = Math.max(.02,M.dur);
  for (let i = 0; i < nb; i++) { const t = Math.max(0,i*BLK/SR-M.t0)/D, u = Math.min(1,t); pos[i] = M.loop ? .5-.5*Math.cos(Math.PI*t) : u*u*(3-2*u); }
  if (M.crack > 0) { let s = 2027; const R = () => (s = s*16807%2147483647)/2147483647, N = Math.round(3+42*M.crack*Math.min(1.6,Math.sqrt(D)+.3)); let tot = 0;
    for (let i = 0; i < N; i++) { const t = M.t0+D*(i ? R()**.8 : .02), v = i ? .05+.95*R()**4 : 1; ev.push({b:Math.floor(t*SR/BLK), v, seed:1+Math.floor(R()*1e6)}); tot += v; }
    ev.sort((a,b) => a.b-b.b); let k = 0, w = 0, y = 0; for (let i = 0; i < nb; i++) { while (k < ev.length && ev[k].b <= i) w += ev[k++].v; y += (w/tot-y)*.12; brk[i] = y; } }
  return {pos, brk, ev};
}
function renderMorph(bk, P, L, R, ex, ne) {
  const M = P.morph, n = L.length, {pos, brk, ev} = morphCurve(M, n), C = M.crack; let peak = 0; for (const m of bk.pairs) if (m.amp > peak) peak = m.amp;
  for (const m of bk.pairs) { if (m.amp < peak*1e-4) continue;
    const h = i => { const v = Math.sin((m.i+1)*12.9898+i*78.233)*43758.5453; return v-Math.floor(v); }, drop = C*(.04+.3*h(1)), lf = Math.log(m.f1/m.f0), ls = Math.log(m.s1/m.s0), floor = (peak*1e-5)**2; const smin = Math.min(m.s0,m.s1), up = m.s1 < m.s0; let x = 0, y = 0, e = 0, lost = 0, G = 1, reach = 0;
    const g = [0,0,0,0], d = [0,0,0,0], at = p => { for (let j = 0; j < 4; j++) d[j] = m.c0[j]+(m.c1[j]-m.c0[j])*p; }; at(pos[0]); for (let j = 0; j < 4; j++) g[j] = d[j];
    for (let b = 0, i = 0; i < n; b++) { const p = pos[b], k = brk[b], f = m.f0*Math.exp(lf*p)*(1-drop*k), sg = m.s0*Math.exp(ls*p)*(1+5*C*k), z = Math.min(n,i+BLK);
      while (e < ev.length && ev[e].b <= b) { const q = Math.sin(ev[e].seed*.137+m.i*3.7+m.i*m.i*.61); y += .32*C*ev[e].v*q*m.hard/G; e++; }
      const mute = f > 19500 ? 0 : 1, rr = Math.exp(-sg/SR), a = rr*Math.cos(2*Math.PI*f/SR), s = rr*Math.sin(2*Math.PI*f/SR); lost += (m.s0*Math.exp(ls*p)-smin)*BLK/SR; const pn = pos[b+1]; reach = Math.max(reach,pn); const ls0 = Math.min(200,lost); G = P.gesture !== 'frapper' ? 1 : Math.exp(Math.max(0, ls0-Math.min(ls0*(up ? 1-pn : pn)**2, up || M.loop ? 3.2/(reach+.001) : 1e9))); at(pn); for (let j = 0; j < 4; j++) d[j] = (d[j]*mute*G-g[j])/BLK;
      for (; i < z; i++) { const t = a*x-s*y+(i < ne ? ex[i] : 0); y = s*x+a*y; x = t; L[i] += g[0]*y+g[1]*x; R[i] += g[2]*y+g[3]*x; g[0] += d[0]; g[1] += d[1]; g[2] += d[2]; g[3] += d[3]; }
      if (i > ne && e >= ev.length && (M.loop || !up || p === 1) && (x*x+y*y)*G*G*m.amp*m.amp < floor && !(M.loop && lost > 0)) break; } }
}
// du modèle au son, avec ou sans métamorphose
function synth(model, mat, P, scale, seconds) {
  if (P.gesture === 'son') { if (!INPUT) P = {...P, gesture:'frapper'}; else if (!P.kg) seconds = INPUT.m.length/SR+Math.min(4,1.5+2*P.sus); }
  if (model.scan && P.gesture === 'frapper') P = {...P, att:{res:model.scan.res, rate:scanSpeed(model.scan, mat, P, scale), g:1/(1+(P.contact/.0003)**2)}};
  const bank = modeBank(model, mat, P, scale), mo = P.morph && bank.length ? morphBank(model, mat, P, scale, bank) : null;
  const tc = P.touch && bank.length ? touchSetup(model, mat, P, scale, bank, mo) : null, s = bank.length ? render(bank, P, seconds, mo, tc) : null;
  return {bank, to:mo && mo.to, s, pts:tc && tc.pts, hits:tc && tc.hits};
}

// Mode entendu comme la note : le plus grave parmi ceux qui dominent
function pitchMode(b) {
  let best = 0; const s = b.map(m => { const e = m.f < 50 ? (m.f/50)**2 : m.f > 1500 ? 1500/m.f : 1, v = e*m.amp*Math.sqrt(Math.min(1.5, 1/m.sg)); if (v > best) best = v; return v; });
  const i = s.findIndex(v => v > .3*best); return Math.max(0,i);
}

function render(bank, P, seconds, mo, tc) {
  const n = Math.round(seconds*SR), L = new Float32Array(n), R = new Float32Array(n);
  const nc = Math.max(2, Math.round(P.contact*SR)); let ex;
  if (P.gesture === 'son') ex = drive(P.contact);
  else if (P.gesture === 'frotter') { const len = Math.min(n, Math.round(SR*1.6)); ex = new Float64Array(len); let s = 99, y = 0, z = 0; const g = Math.exp(-1/(P.contact*SR*.5));
    for (let i = 0; i < len; i++) { s = (s*16807)%2147483647; y = y*g+(1-g)*(s/1073741823.5-1); z += (y-z)*.5; const t = i/len; ex[i] = z*Math.pow(Math.sin(Math.PI*Math.pow(t,.7)),1.5); } }
  else { ex = new Float64Array(nc); for (let i = 0; i < nc; i++) ex[i] = Math.sin(Math.PI*(i+.5)/nc)*Math.PI/(2*nc); }
  const ne = Math.min(n, ex.length); let peak = 0; for (const m of bank) if (m.amp > peak) peak = m.amp;
  if (tc) renderTouch(tc, P, L, R, ex, ne);
  else if (mo) renderMorph(mo, P, L, R, ex, ne);
  else for (const m of bank) {
    if (m.amp < peak*1e-4) continue;
    const r = Math.exp(-m.sg/SR), a = r*Math.cos(2*Math.PI*m.f/SR), b = r*Math.sin(2*Math.PI*m.f/SR), [c0,c1,c2,c3] = m.c;
    const end = Math.min(n, ne+Math.ceil(SR*Math.log(m.amp/(peak*2e-5))/m.sg)); let x = 0, y = 0, i = 0;
    for (; i < ne; i++) { const t = a*x-b*y+ex[i]; y = b*x+a*y; x = t; L[i] += c0*y+c1*x; R[i] += c2*y+c3*x; }
    for (; i < end; i++) { const t = a*x-b*y; y = b*x+a*y; x = t; L[i] += c0*y+c1*x; R[i] += c2*y+c3*x; }
  }
  if (P.gesture === 'son') mixDry(L, R, P.mix);
  if (P.att) addAttack(L, R, P.att.res, P.att.rate, P.att.g);
  if (P.skin) drumPost(L, R, P);
  // coupe la fin inaudible, normalise à -1 dB, fondu
  let pk = 1e-20; for (let i = 0; i < n; i++) { const v = Math.max(Math.abs(L[i]),Math.abs(R[i])); if (v > pk) pk = v; }
  let e = n-1; const th = pk*2.5e-4; while (e > 2000 && Math.abs(L[e]) < th && Math.abs(R[e]) < th) e--;
  e = Math.min(n, e+400); const g = .89/pk, fo = Math.min(e>>1, e === n ? Math.round(SR*.25) : 400), l = L.slice(0,e), rr = R.slice(0,e);
  for (let i = 0; i < e; i++) { const v = g*(i > e-fo ? ((e-1-i)/fo)**2 : 1); l[i] *= v; rr[i] *= v; }
  return [l, rr];
}

/* ---------- fichiers MPC ---------- */

const NOTES = ['C','C#','D','D#','E','F','F#','G','G#','A','A#','B'];
const noteName = m => NOTES[m%12]+(Math.floor(m/12)-2); // convention MPC : 60 = C3
const midiHz = m => 440*2**((m-69)/12);

function wav([l,r], root) {
  const n = l.length, size = 44+n*4+68, b = new ArrayBuffer(size), v = new DataView(b), s = (o,t) => { for (let i = 0; i < t.length; i++) v.setUint8(o+i, t.charCodeAt(i)); };
  s(0,'RIFF'); v.setUint32(4,size-8,true); s(8,'WAVEfmt '); v.setUint32(16,16,true); v.setUint16(20,1,true); v.setUint16(22,2,true); v.setUint32(24,SR,true); v.setUint32(28,SR*4,true); v.setUint16(32,4,true); v.setUint16(34,16,true); s(36,'data'); v.setUint32(40,n*4,true);
  const o = new Int16Array(b, 44, n*2); for (let i = 0; i < n; i++) { o[2*i] = Math.round(l[i]*32767); o[2*i+1] = Math.round(r[i]*32767); }
  const p = 44+n*4; s(p,'smpl'); v.setUint32(p+4,60,true); v.setUint32(p+16,Math.round(1e9/SR),true); v.setUint32(p+20,root,true); // sans boucle
  return new Uint8Array(b);
}

function xpm(name, groups, oneShot) {
  const t = (k,v) => `<${k}>${v}</${k}>`, z = '0.000000';
  const layer = (n,l) => `<Layer number="${n}">`+t('Active',l?'True':'False')+t('Volume','1.000000')+t('Pan','0.500000')+t('Pitch',z)+t('TuneCoarse',0)+t('TuneFine',0)
    +t('VelStart',l?l.v0:0)+t('VelEnd',l?l.v1:127)+t('SampleStart',0)+t('SampleEnd',0)+t('LoopStart',0)+t('LoopEnd',0)+t('LoopCrossfadeLength',0)+t('LoopTune',0)
    +t('RootNote',l?l.root+1:0)+t('KeyTrack','True')+t('SampleName',l?l.file:'')+t('PitchRandom',z)+t('VolumeRandom',z)+t('PanRandom',z)+t('OffsetRandom',z)+t('SampleFile','')
    +t('SliceIndex',129)+t('Direction',0)+t('Offset',0)+t('SliceStart',0)+t('SliceEnd',l?l.len:0)+t('SliceLoopStart',0)+t('SliceLoop',0)+'</Layer>\n';
  const inst = (g,i) => `<Instrument number="${i+1}">`+t('Volume','0.707946')+t('Mute','False')+t('Solo','False')+t('Pan','0.500000')+t('TuneCoarse',0)+t('TuneFine',0)+t('Mono','False')+t('Polyphony',0)
    +t('LowNote',g.lo)+t('HighNote',g.hi)+t('IgnoreBaseNote','False')+t('ZonePlay',1)+t('OneShot',oneShot?'True':'False')+t('FilterType',0)+t('Cutoff','1.000000')+t('Resonance',z)
    +t('VolumeHold',z)+t('VolumeDecayType','True')+t('VolumeADEnvelope','False')+t('VolumeAttack',z)+t('VolumeDecay',z)+t('VolumeSustain','1.000000')+t('VolumeRelease','0.460000')+t('VelocitySensitivity','1.000000')
    +t('TriggerMode',oneShot?0:2)+'\n<Layers>\n'+[0,1,2,3].map(k => layer(k+1,g.layers[k])).join('')+'</Layers></Instrument>\n';
  return '<?xml version="1.0" encoding="UTF-8"?>\n\n<MPCVObject>\n<Version>'+t('File_Version','2.1')+t('Application','MPC-V')+t('Application_Version','2.11.6.6')+t('Platform','Linux')+'</Version>\n<Program type="Keygroup">\n'
    +t('ProgramName',name)+t('Volume','0.707946')+t('Mute','False')+t('Solo','False')+t('Pan','0.500000')+t('Pitch',z)+t('TuneCoarse',0)+t('TuneFine',0)+t('Mono','False')+t('Program_Polyphony',32)
    +t('KeygroupNumKeygroups',groups.length)+t('KeygroupPitchBendRange','0.160000')+'\n<Instruments>\n'+groups.map(inst).join('')+'</Instruments>\n</Program>\n</MPCVObject>\n';
}

let CRC; function crc32(u) { if (!CRC) { CRC = new Uint32Array(256); for (let i = 0; i < 256; i++) { let c = i; for (let k = 0; k < 8; k++) c = c&1 ? 0xEDB88320^(c>>>1) : c>>>1; CRC[i] = c; } } let c = -1; for (let i = 0; i < u.length; i++) c = CRC[(c^u[i])&255]^(c>>>8); return (c^-1)>>>0; }
function zipParts(files) { // sans compression ; renvoie des morceaux pour un Blob
  const parts = [], cen = [], enc = new TextEncoder(); let off = 0; const d = new Date(), dt = ((d.getFullYear()-1980)<<9)|((d.getMonth()+1)<<5)|d.getDate(), tm = (d.getHours()<<11)|(d.getMinutes()<<5)|(d.getSeconds()>>1);
  for (const f of files) { const nm = enc.encode(f.name), c = crc32(f.data), mk = cd => { const b = new Uint8Array((cd?46:30)+nm.length), v = new DataView(b.buffer); let o = 0; v.setUint32(0,cd?0x02014b50:0x04034b50,true); o = 4; if (cd) { v.setUint16(o,20,true); o += 2; } v.setUint16(o,20,true); v.setUint16(o+2,0,true); v.setUint16(o+4,0,true); v.setUint16(o+6,tm,true); v.setUint16(o+8,dt,true); v.setUint32(o+10,c,true); v.setUint32(o+14,f.data.length,true); v.setUint32(o+18,f.data.length,true); v.setUint16(o+22,nm.length,true); if (cd) v.setUint32(42,off,true); b.set(nm,cd?46:30); return b; };
    const a = mk(false); cen.push(mk(true)); parts.push(a, f.data); off += a.length+f.data.length; }
  let cs = 0; for (const c of cen) cs += c.length; const e = new Uint8Array(22), v = new DataView(e.buffer); v.setUint32(0,0x06054b50,true); v.setUint16(8,files.length,true); v.setUint16(10,files.length,true); v.setUint32(12,cs,true); v.setUint32(16,off,true);
  return [...parts, ...cen, e];
}

/* O : lo, hi, step, layers (1|2|3), seconds, oneShot, name */
function keygroup(model, mat, P, refF, O, progress) {
  const roots = []; for (let m = O.lo; m <= O.hi; m += O.step) roots.push(m);
  const files = [], groups = [], tot = roots.length*O.layers, VZ = {1:[[0,127]],2:[[0,79],[80,127]],3:[[0,49],[50,99],[100,127]]}[O.layers], CT = {1:[1],2:[1.9,.8],3:[2.6,1.3,.7]}[O.layers];
  roots.forEach((root,i) => {
    const sc = midiHz(root)/refF, g = {lo:i ? roots[i-1]+Math.floor(O.step/2)+1 : 0, hi:i < roots.length-1 ? root+Math.floor(O.step/2) : 127, layers:[]};
    VZ.forEach((vz,k) => { const Q = {...P, kg:true, contact:model.scan ? P.contact+(CT[k]-CT[CT.length-1])*.0005 : P.contact*CT[k]/Math.sqrt(sc), glide:(P.glide||0)*(O.layers > 1 ? (k+1)/O.layers : 1)}, s = synth(model, mat, Q, sc, O.seconds).s;
      if (!s) { progress && progress(files.length/tot); return; }
      const file = `${O.name}_${noteName(root).replace('#','s').replace('-','m')}${O.layers > 1 ? '_v'+(k+1) : ''}`;
      files.push({name:`${O.name}/${file}.WAV`, data:wav(s,root)}); g.layers.push({file, root, v0:vz[0], v1:vz[1], len:s[0].length}); progress && progress(files.length/tot); });
    if (g.layers.length) groups.push(g); });
  files.unshift({name:`${O.name}/${O.name}.xpm`, data:new TextEncoder().encode(xpm(O.name,groups,O.oneShot))});
  return files;
}
/* ---------- messages avec la page ---------- */
if (typeof WorkerGlobalScope !== 'undefined') {
  let model = null, src = null; const alts = new Map();
  const withAlt = (m, make) => { alts.clear(); m.alt = n => { if (!alts.has(n)) alts.set(n, make(MATERIALS[n])); return alts.get(n) || m; }; return m; };
  self.onmessage = ({data:d}) => { try {
    const mat = MATERIALS[d.mat];
    if (d.op === 'input') return postMessage({id:d.id, ...setInput(d)});
    if (d.op === 'scan') { const o = scan(d.L, d.R); return postMessage({id:d.id, ...o}); }
    if (d.op === 'model' && d.vol === 'scan') { if (d.alpha) src = d; model = withAlt({scan:d.scan}, () => null); return postMessage({id:d.id, scan:true}); }
    if (d.op === 'model') {
      if (d.alpha) src = d; model = null; if (!src) return postMessage({id:d.id, empty:true});
      if (d.vol && d.vol !== 'plaque' && d.vol !== 'peau') { const v = buildVolume(src.alpha, src.W, src.H, mat, d.vol, d.relief, d.t); if (!v) return postMessage({id:d.id, empty:true});
        model = withAlt({vol:v}, b => { const w = buildVolume(src.alpha, src.W, src.H, b, d.vol, d.relief, d.t); return w && {vol:w}; }); const loops = contours(keepLargest(src.alpha, src.W, src.H).a, src.W, src.H).map(l => smoothLoop(l,3));
        return postMessage({id:d.id, vol:true, P:v.P, N:v.N, T:v.T, loops, phi:v.phi, n:v.n, nm:v.nm, shell:v.shell}); }
      const skin = d.vol === 'peau', mesh = buildMesh(src.alpha, src.W, src.H, skin ? 1300 : 1000); if (!mesh) return postMessage({id:d.id, empty:true});
      model = {mesh, sol:skin ? solveSkin(mesh, 100) : solveModes(mesh, mat, 130)}; withAlt(model, b => ({mesh, sol:skin ? model.sol : solveModes(mesh, b, 130)}));
      return postMessage({id:d.id, X:mesh.X, Y:mesh.Y, T:mesh.T, size:mesh.size, loops:mesh.loops, skin, phi:model.sol.phi, n:model.sol.n, nm:model.sol.nm});
    }
    if (!model) return postMessage({id:d.id, empty:true});
    if (d.op === 'hit') { const {bank:b, s, to, pts, hits} = synth(model, mat, d.P, d.scale || 1, d.seconds);
      if (!b.length) return postMessage({id:d.id, silent:true});
      return postMessage({id:d.id, s, to, hits, pts:pts && model.mesh ? pts.map(i => [model.mesh.X[i],model.mesh.Y[i]]) : null, pitch:pitchMode(b), modes:b.map(m => ({k:m.k, f:m.f, sg:m.sg, amp:m.amp}))}, [s[0].buffer, s[1].buffer]); }
    if (d.op === 'export') { const files = keygroup(model, mat, d.P, d.refF, d.O, p => postMessage({id:d.id, progress:p}));
      return postMessage({id:d.id, zip:new Blob(zipParts(files), {type:'application/zip'}), count:files.length-1}); }
    if (d.op === 'wav') { return postMessage({id:d.id, wav:new Blob([wav(synth(model, mat, d.P, 1, d.seconds).s, d.root)], {type:'audio/wav'})}); }
  } catch (e) { postMessage({id:d.id, error:String(e && e.message || e)}); } };
}
